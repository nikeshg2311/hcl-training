package com.hcl.students.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record StudentRequest(
        @Schema(example = "Asha Rao") @NotBlank @Size(max = 100) String name,
        @Schema(example = "asha@example.org") @NotBlank @Email @Size(max = 254) String email,
        @Schema(example = "Java") @NotBlank @Size(max = 100) String course
) {}
