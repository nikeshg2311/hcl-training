package com.hcl.jfs27.ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.hcl.jfs27.ticket.validation.ValidPriority;
import jakarta.validation.constraints.*;

@Schema(description = "Ticket Update Request", example = """
        {"priority":"MEDIUM"}
        """)
public record TicketUpdateRequest(
        @Schema(allowableValues = {"OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"})
        @Pattern(regexp = "(?i)\\s*(OPEN|IN_PROGRESS|RESOLVED|CLOSED)\\s*", message = "must be OPEN, IN_PROGRESS, RESOLVED or CLOSED") String status,
        @Schema(allowableValues = {"LOW", "MEDIUM", "HIGH", "CRITICAL"})
        @ValidPriority String priority,
        @Pattern(regexp = "(?sU).*\\S.*", message = "must not be blank") @Size(max = 4000) String description
) {
}
