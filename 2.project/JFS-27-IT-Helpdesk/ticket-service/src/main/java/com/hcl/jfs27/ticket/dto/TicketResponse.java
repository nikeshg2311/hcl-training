package com.hcl.jfs27.ticket.dto;

import java.time.LocalDateTime;

public record TicketResponse(
        Long ticketId,
        String title,
        String description,
        String category,
        String priority,
        String status,
        String createdBy,
        String assignedTo,
        LocalDateTime closedAt
) {
}