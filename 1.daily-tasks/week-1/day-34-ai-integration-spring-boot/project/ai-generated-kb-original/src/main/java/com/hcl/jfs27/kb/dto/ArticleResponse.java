package com.hcl.jfs27.kb.dto;

import com.hcl.jfs27.kb.ArticleStatus;

import java.time.LocalDateTime;

public record ArticleResponse(
        Long id,
        Long authorId,
        String title,
        String content,
        ArticleStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
