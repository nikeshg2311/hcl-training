package com.hcl.jfs27.ticket.dto;

public record TicketUpdateRequest(
        String status,
        String priority,
        String description
) {
}