package com.hcl.jfs27.ticket.dto;

import com.hcl.jfs27.ticket.validation.ValidPriority;
import jakarta.validation.constraints.*;

public record TicketCreateRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 4000) String description,
        @NotBlank @Size(max = 100) String category,
        @NotNull @ValidPriority String priority,
        @NotBlank @Size(max = 150) String createdBy
) {
}
