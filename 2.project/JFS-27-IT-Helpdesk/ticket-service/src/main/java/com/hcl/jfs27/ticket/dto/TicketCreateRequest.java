package com.hcl.jfs27.ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hcl.jfs27.ticket.validation.ValidPriority;
import jakarta.validation.constraints.*;

@Schema(description = "Ticket Create Request", example = """
        {"title":"VPN unavailable","description":"Cannot connect","category":"Network","priority":"HIGH","createdBy":"Sam"}
        """)
public record TicketCreateRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 4000) String description,
        @NotBlank @Size(max = 100) String category,
        @Schema(allowableValues = {"LOW", "MEDIUM", "HIGH", "CRITICAL"})
        @NotNull @ValidPriority String priority,
        @NotBlank @Size(max = 150) String createdBy
) {
}
