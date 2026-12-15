package com.hcl.jfs27.ticket.controller;

import com.hcl.jfs27.ticket.dto.TicketCreateRequest;
import com.hcl.jfs27.ticket.dto.TicketUpdateRequest;
import com.hcl.jfs27.ticket.dto.TicketResponse;
import com.hcl.jfs27.ticket.service.TicketApiService;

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
    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @RequestBody TicketCreateRequest request) {

        TicketResponse response =
                ticketApiService.createTicket(request);

        URI location = URI.create(
                "/api/v1/tickets/" + response.ticketId());

        return ResponseEntity
                .created(location)
                .body(response);
    }

    // 2. Retrieve all tickets with optional filters
    @GetMapping
    public ResponseEntity<List<TicketResponse>> getAllTickets(
            @RequestParam(name = "status", required = false)
            String status,

            @RequestParam(name = "priority", required = false)
            String priority) {

        return ResponseEntity.ok(
                ticketApiService.getAllTickets(status, priority));
    }

    // 3. Retrieve a specific ticket
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicketById(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                ticketApiService.getTicketById(id));
    }

    // 4. Partially update a ticket
    @PatchMapping("/{id}")
    public ResponseEntity<TicketResponse> updateTicket(
            @PathVariable("id") Long id,
            @RequestBody TicketUpdateRequest request) {

        return ResponseEntity.ok(
                ticketApiService.updateTicket(id, request));
    }
}