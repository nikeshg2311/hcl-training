package com.hcl.jfs27.ticket.dto;

import jakarta.validation.constraints.*;

public record CommentCreateRequest(
        @NotBlank @Size(max = 150) String author,
        @NotBlank @Size(max = 4000) String content
) {
}
