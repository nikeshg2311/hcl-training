package com.hcl.jfs27.ticket.service;

import com.hcl.jfs27.ticket.dto.TicketCreateRequest;
import com.hcl.jfs27.ticket.dto.TicketUpdateRequest;
import com.hcl.jfs27.ticket.dto.TicketResponse;
import com.hcl.jfs27.ticket.dto.CommentCreateRequest;
import com.hcl.jfs27.ticket.dto.CommentResponse;

import com.hcl.jfs27.ticket.entity.*;
import com.hcl.jfs27.ticket.repository.*;
import org.springframework.data.domain.Page;
import com.hcl.jfs27.ticket.dto.TicketBatchRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import model.TicketStatus;


import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import com.hcl.jfs27.ticket.validation.PriorityValidator;
import java.util.Locale;
import java.time.LocalDateTime;

@Service
@Transactional
public class TicketApiService {
    private final TicketRecordRepository tickets;
    private final CategoryRepository categories;
    private final RequesterRepository requesters;
    private final TicketCommentRepository comments;

    public TicketApiService(TicketRecordRepository tickets, CategoryRepository categories,
                            RequesterRepository requesters, TicketCommentRepository comments) {
        this.tickets = tickets;
        this.categories = categories;
        this.requesters = requesters;
        this.comments = comments;
    }

    // Public display names never grant access to real accounts.
    private Requester contact(String name) {
        String email = UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8)) + "@api.invalid";
        return requesters.findByEmail(email)
                .orElseGet(() -> requesters.save(new Requester(name, email)));
    }

    // Create a new ticket
    public TicketResponse createTicket(
            TicketCreateRequest request) {
        return createTicket(request, null);
    }

    public TicketResponse createTicket(TicketCreateRequest request, String verifiedOwner) {

        if (request == null) {
            throw badRequest("Request body is required");
        }

        String title = requireText(request.title(), "Title");

        String description = requireText(
                request.description(), "Description");

        String category = requireText(
                request.category(), "Category");

        String createdBy = requireText(
                request.createdBy(), "CreatedBy");

        String priority = validatePriority(request.priority());

        Category type = categories.findByNameIgnoreCase(category)
                .orElseGet(() -> categories.save(new Category(category)));
        TicketRecord ticket = new TicketRecord(contact(createdBy), type, tickets.defaultGroupId(),
                tickets.defaultPolicyId(), title, description, priority);
        ticket.setOwnerUsername(verifiedOwner);
        return toResponse(tickets.save(ticket));
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getAllTickets(String status, String priority, Pageable paging) {
        String statusFilter = status == null
                ? null : validateStatus(status);

        String priorityFilter = priority == null
                ? null : validatePriority(priority);

        if (paging.isPaged() && paging.getOffset() > Integer.MAX_VALUE) {
            // JPA cannot represent this offset, but clients still need the filtered total.
            return new org.springframework.data.domain.PageImpl<>(List.of(), paging,
                    tickets.countMatches(statusFilter, priorityFilter));
        }
        return tickets.search(statusFilter, priorityFilter, paging).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicketById(Long id) {

        return toResponse(findTicket(id));
    }

    // The outer transaction commits only when every change succeeds.
    @Transactional
    public List<TicketResponse> updateBatch(TicketBatchRequest batch) {
        return batch.changes().stream()
                .map(change -> updateTicket(change.id(), change.update(), change.version())).toList();
    }

    // Partially update a ticket
    public TicketResponse updateTicket(
            Long id, TicketUpdateRequest request) {

        return updateTicket(id, request, null);
    }

    public TicketResponse updateTicket(Long id, TicketUpdateRequest request, Long expectedVersion) {
        if (expectedVersion != null && expectedVersion < 0) {
            throw badRequest("Version must be non-negative");
        }
        TicketRecord ticket = findTicket(id);
        if (expectedVersion != null && ticket.getVersion() != expectedVersion) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stale ticket version. Reload and retry.");
        }

        if (request == null) {
            throw badRequest("Request body is required");
        }

        if (request.status() == null
                && request.priority() == null
                && request.description() == null) {

            throw badRequest(
                    "At least one update field is required");
        }

        // Validate all fields before modifying the ticket
        String newStatus = request.status() == null
                ? ticket.getStatus()
                : validateStatus(request.status());

        String newPriority = request.priority() == null
                ? ticket.getPriority()
                : validatePriority(request.priority());

        String newDescription = request.description() == null
                ? ticket.getDescription()
                : requireText(request.description(), "Description");

        if ("CLOSED".equals(ticket.getStatus()) && !"CLOSED".equals(newStatus)) {
            if (!"OPEN".equals(newStatus)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Closed tickets must be reopened first");
            }
            if (ticket.getClosedAt() == null || LocalDateTime.now().isAfter(ticket.getClosedAt().plusDays(3))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The three-day reopening window has expired.");
            }
        }
        // Flush so the response includes the new version. The transaction still controls commit.
        ticket.update(newStatus, newPriority, newDescription);
        tickets.flush();
        return toResponse(ticket);
    }

    public CommentResponse addComment(Long ticketId, CommentCreateRequest request) {
        TicketRecord ticket = findTicket(ticketId);
        String author = requireText(request.author(), "Comment author");
        String content = requireText(request.content(), "Comment content");
        TicketComment saved = comments.save(new TicketComment(ticket, contact(author), content));
        return commentResponse(ticketId, saved);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> getComments(Long ticketId) {
        findTicket(ticketId);
        return comments.findByTicketIdAndInternalFalseOrderByIdAsc(ticketId).stream()
                .map(comment -> commentResponse(ticketId, comment)).toList();
    }

    private CommentResponse commentResponse(Long ticketId, TicketComment comment) {
        return new CommentResponse(comment.getId(), ticketId, comment.getAuthor().getName(),
                comment.getContent(), comment.getCreatedAt());
    }

    private TicketRecord findTicket(Long id) {
        if (id == null || id <= 0) {
            throw badRequest("Ticket ID must be positive");
        }
        return tickets.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket not found: " + id));
    }

    // Validate required text
    private String requireText(String value, String field) {

        if (value == null || value.isBlank()) {
            throw badRequest(field + " is required");
        }

        return value.trim();
    }

    // Validate priority
    private String validatePriority(String priority) {

        String value = requireText(priority, "Priority")
                .toUpperCase(Locale.ROOT);

        if (!PriorityValidator.isAllowed(value)) {
            throw badRequest(
                    "Priority must be LOW, MEDIUM, HIGH or CRITICAL");
        }

        return value;
    }

    // Validate status
    private String validateStatus(String status) {

        String value = requireText(status, "Status")
                .toUpperCase(Locale.ROOT);

        try {
            return TicketStatus.valueOf(value).name();

        } catch (IllegalArgumentException exception) {

            throw badRequest(
                    "Status must be OPEN, IN_PROGRESS, RESOLVED or CLOSED");
        }
    }

    // Generate a 400 Bad Request exception
    private ResponseStatusException badRequest(String message) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST, message);
    }

    // Mapping layer: Entity to Response DTO
    private TicketResponse toResponse(TicketRecord ticket) {

        return new TicketResponse(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory().getName(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getRequester().getName(),
                "",
                ticket.getClosedAt(),
                ticket.getVersion()
        );
    }
}
