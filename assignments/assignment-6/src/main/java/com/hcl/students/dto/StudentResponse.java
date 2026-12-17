package com.hcl.students.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record StudentResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Asha Rao") String name,
        @Schema(example = "asha@example.org") String email,
        @Schema(example = "Java") String course
) {}
