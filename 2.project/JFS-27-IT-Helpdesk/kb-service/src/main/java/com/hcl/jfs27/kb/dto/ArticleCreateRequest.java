package com.hcl.jfs27.kb.dto;

import com.hcl.jfs27.kb.ArticleStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ArticleCreateRequest(
        @NotNull @Positive Long authorId,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 16000) String content,
        ArticleStatus status
) {
}
