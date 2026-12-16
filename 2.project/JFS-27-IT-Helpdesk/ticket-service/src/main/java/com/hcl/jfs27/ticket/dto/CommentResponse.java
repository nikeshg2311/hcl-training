package com.hcl.jfs27.ticket.dto;

import java.time.LocalDateTime;

public record CommentResponse(
        Long commentId,
        Long ticketId,
        String author,
        String content,
        LocalDateTime createdAt
) {
}