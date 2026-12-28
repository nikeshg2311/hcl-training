package com.hcl.jfs27.kb.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArticleUpdateRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 16000) String content
) {
}
