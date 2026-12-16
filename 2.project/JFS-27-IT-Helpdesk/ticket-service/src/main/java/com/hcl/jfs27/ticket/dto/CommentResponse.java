package com.hcl.jfs27.ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Comment Response", example = """
        {"commentId":1,"ticketId":1,"author":"Sam","content":"Still unable to connect.","createdAt":"2026-12-16T10:30:00"}
        """)
public record CommentResponse(
        Long commentId,
        Long ticketId,
        String author,
        String content,
        LocalDateTime createdAt
) {
}
