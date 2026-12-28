package com.hcl.jfs27.kb.dto;

import java.util.List;

public record ArticlePageResponse(
        List<ArticleResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
