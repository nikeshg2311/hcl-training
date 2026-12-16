package com.hcl.jfs27.ticket.dto;

import com.hcl.jfs27.ticket.validation.ValidPriority;
import jakarta.validation.constraints.*;

public record TicketUpdateRequest(
        @Pattern(regexp = "(?i)\\s*(OPEN|IN_PROGRESS|RESOLVED|CLOSED)\\s*", message = "must be OPEN, IN_PROGRESS, RESOLVED or CLOSED") String status,
        @ValidPriority String priority,
        @Pattern(regexp = "(?sU).*\\S.*", message = "must not be blank") @Size(max = 4000) String description
) {
}
