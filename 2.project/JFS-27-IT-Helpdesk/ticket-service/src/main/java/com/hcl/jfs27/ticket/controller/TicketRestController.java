package com.hcl.jfs27.ticket.controller;

import com.hcl.jfs27.ticket.dto.TicketCreateRequest;
import com.hcl.jfs27.ticket.dto.TicketUpdateRequest;
import com.hcl.jfs27.ticket.dto.TicketResponse;
import com.hcl.jfs27.ticket.dto.CommentCreateRequest;
import com.hcl.jfs27.ticket.dto.CommentResponse;
import com.hcl.jfs27.ticket.service.TicketApiService;

import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketRestController {

    private final TicketApiService ticketApiService;

    public TicketRestController(
            TicketApiService ticketApiService) {

        this.ticketApiService = ticketApiService;
    }

    // 1. Create a new ticket
    @PostMapping(
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            },
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody TicketCreateRequest request) {

        TicketResponse response =
                ticketApiService.createTicket(request);

        URI location = URI.create(
                "/api/v1/tickets/" + response.ticketId());

        return ResponseEntity
                .created(location)
                .body(response);
    }

    // 2. Retrieve all tickets with optional filters
    @GetMapping(
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<List<TicketResponse>> getAllTickets(
            @RequestParam(name = "status", required = false)
            String status,

            @RequestParam(name = "priority", required = false)
            String priority) {

        return ResponseEntity.ok(
                ticketApiService.getAllTickets(status, priority));
    }

    // 3. Retrieve a specific ticket
    @GetMapping(
            value = "/{id}",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<TicketResponse> getTicketById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                ticketApiService.getTicketById(id));
    }

    // 4. Partially update a ticket
    @PatchMapping(
            value = "/{id}",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            },
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<TicketResponse> updateTicket(
            @PathVariable("id") Long id,
            @Valid @RequestBody TicketUpdateRequest request) {

        return ResponseEntity.ok(
                ticketApiService.updateTicket(id, request));
    }

    // 5. Add a public comment to a ticket
    @PostMapping(
            value = "/{id}/comments",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            },
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable("id") Long id,
            @Valid @RequestBody CommentCreateRequest request) {

        CommentResponse response =
                ticketApiService.addComment(id, request);

        return ResponseEntity
                .status(201)
                .body(response);
    }

    // 6. Retrieve all public comments for a ticket
    @GetMapping(
            value = "/{id}/comments",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<List<CommentResponse>> getComments(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                ticketApiService.getComments(id));
    }
}