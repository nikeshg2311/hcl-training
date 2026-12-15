package com.hcl.jfs27.ticket.dto;

public record TicketCreateRequest(
        String title,
        String description,
        String category,
        String priority,
        String createdBy
) {
}