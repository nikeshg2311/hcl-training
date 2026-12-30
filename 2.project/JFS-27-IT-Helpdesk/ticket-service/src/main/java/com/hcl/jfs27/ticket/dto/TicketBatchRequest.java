package com.hcl.jfs27.ticket.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

@Schema(example = """
        {"changes":[{"id":1,"version":0,"update":{"status":"IN_PROGRESS"}}]}
        """)
public record TicketBatchRequest(@NotEmpty @Size(max = 50) List<@NotNull @Valid Change> changes) {
    public record Change(@NotNull @Positive Long id, @NotNull @PositiveOrZero Long version,
                         @NotNull @Valid TicketUpdateRequest update) {}
}
