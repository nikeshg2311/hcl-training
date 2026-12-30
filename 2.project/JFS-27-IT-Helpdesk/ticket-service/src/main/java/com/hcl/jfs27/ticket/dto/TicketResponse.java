package com.hcl.jfs27.ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Ticket Response", example = """
        {"ticketId":1,"title":"VPN unavailable","description":"Cannot connect","category":"Network","priority":"HIGH","createdBy":"Sam","status":"OPEN","assignedTo":"","closedAt":null,"version":0}
        """)
public record TicketResponse(
        Long ticketId,
        String title,
        String description,
        String category,
        @Schema(allowableValues = {"LOW", "MEDIUM", "HIGH", "CRITICAL"})
        String priority,
        @Schema(allowableValues = {"OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"})
        String status,
        String createdBy,
        String assignedTo,
        @Schema(nullable = true) LocalDateTime closedAt,
        long version
) {
}
