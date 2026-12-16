package com.hcl.jfs27.ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Comment Create Request", example = """
        {"author":"Sam","content":"Still unable to connect."}
        """)
public record CommentCreateRequest(
        @NotBlank @Size(max = 150) String author,
        @NotBlank @Size(max = 4000) String content
) {
}
