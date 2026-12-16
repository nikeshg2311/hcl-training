package com.hcl.jfs27.ticket.service;

import com.hcl.jfs27.ticket.dto.TicketCreateRequest;
import com.hcl.jfs27.ticket.dto.TicketUpdateRequest;
import com.hcl.jfs27.ticket.dto.TicketResponse;
import com.hcl.jfs27.ticket.dto.CommentCreateRequest;
import com.hcl.jfs27.ticket.dto.CommentResponse;

import model.Ticket;
import model.TicketStatus;
import service.TicketService;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.time.LocalDateTime;

@Service
public class TicketApiService {

    private final TicketService ticketService;

    private static final Set<String> VALID_PRIORITIES =
            Set.of("LOW", "MEDIUM", "HIGH", "CRITICAL");

    // Day 29: In-memory public comment storage
    private final Map<Long, List<CommentResponse>> comments =
            new LinkedHashMap<>();

    private long nextCommentId = 1;

    public TicketApiService(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // 1. Create a new ticket
    public synchronized TicketResponse createTicket(
            TicketCreateRequest request) {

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

        long ticketId = ticketService.getAllTickets()
                .stream()
                .mapToLong(Ticket::getTicketId)
                .max()
                .orElse(0L) + 1;

        Ticket ticket = new Ticket(
                ticketId,
                title,
                description,
                category,
                priority,
                "OPEN",
                createdBy,
                ""
        );

        ticketService.createTicket(ticket);

        return toResponse(ticket);
    }

    // 2. Retrieve all tickets with optional filters
    public synchronized List<TicketResponse> getAllTickets(
            String status, String priority) {

        String statusFilter = status == null
                ? null : validateStatus(status);

        String priorityFilter = priority == null
                ? null : validatePriority(priority);

        return ticketService.getAllTickets()
                .stream()
                .filter(ticket -> statusFilter == null
                        || ticket.getStatus()
                        .equalsIgnoreCase(statusFilter))
                .filter(ticket -> priorityFilter == null
                        || ticket.getPriority()
                        .equalsIgnoreCase(priorityFilter))
                .map(this::toResponse)
                .toList();
    }

    // 3. Retrieve a ticket by ID
    public synchronized TicketResponse getTicketById(Long id) {

        return toResponse(findTicket(id));
    }

    // 4. Partially update a ticket
    public synchronized TicketResponse updateTicket(
            Long id, TicketUpdateRequest request) {

        Ticket ticket = findTicket(id);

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

        // Preserve existing reopening business rule
        if (!ticket.getStatus().equals(newStatus)) {

            if (ticket.getStatusType() == TicketStatus.CLOSED) {

                if (!newStatus.equals("OPEN")) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Closed tickets must be reopened first");
                }

                try {
                    ticketService.reopenTicket(id);

                } catch (IllegalStateException exception) {

                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            exception.getMessage());
                }

            } else if (newStatus.equals("CLOSED")) {

                ticketService.closeTicket(id);

            } else {

                ticketService.updateTicketStatus(id, newStatus);
            }
        }

        if (request.priority() != null) {
            ticket.setPriority(newPriority);
        }

        if (request.description() != null) {
            ticket.setDescription(newDescription);
        }

        return toResponse(ticket);
    }

    // 5. Add a public comment to a ticket
    public synchronized CommentResponse addComment(
            Long ticketId, CommentCreateRequest request) {

        // Ensure the parent ticket exists
        findTicket(ticketId);

        if (request == null) {
            throw badRequest("Request body is required");
        }

        String author = requireText(
                request.author(), "Comment author");

        String content = requireText(
                request.content(), "Comment content");

        // Create a new comment
        CommentResponse comment = new CommentResponse(
                nextCommentId++,
                ticketId,
                author,
                content,
                LocalDateTime.now()
        );

        // Create a comment list if it does not exist
        comments.computeIfAbsent(
                ticketId, id -> new ArrayList<>()
        ).add(comment);

        return comment;
    }

    // 6. Retrieve all public comments for a ticket
    public synchronized List<CommentResponse> getComments(
            Long ticketId) {

        // Return 404 if the ticket does not exist
        findTicket(ticketId);

        // Return an empty list if no comments exist
        return List.copyOf(
                comments.getOrDefault(ticketId, List.of())
        );
    }

    // 7. Find a ticket or return 404
    private Ticket findTicket(Long id) {

        return ticketService.findTicketById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket not found: " + id));
    }

    // 8. Validate required text
    private String requireText(String value, String field) {

        if (value == null || value.isBlank()) {
            throw badRequest(field + " is required");
        }

        return value.trim();
    }

    // 9. Validate priority
    private String validatePriority(String priority) {

        String value = requireText(priority, "Priority")
                .toUpperCase(Locale.ROOT);

        if (!VALID_PRIORITIES.contains(value)) {
            throw badRequest(
                    "Priority must be LOW, MEDIUM, HIGH or CRITICAL");
        }

        return value;
    }

    // 10. Validate status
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

    // 11. Generate a 400 Bad Request exception
    private ResponseStatusException badRequest(String message) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST, message);
    }

    // 12. Mapping layer: Entity to Response DTO
    private TicketResponse toResponse(Ticket ticket) {

        return new TicketResponse(
                ticket.getTicketId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getCreatedBy(),
                ticket.getAssignedTo(),
                ticket.getClosedAt().orElse(null)
        );
    }
}