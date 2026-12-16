package com.hcl.jfs27.ticket.dto;

public record CommentCreateRequest(
        String author,
        String content
) {
}