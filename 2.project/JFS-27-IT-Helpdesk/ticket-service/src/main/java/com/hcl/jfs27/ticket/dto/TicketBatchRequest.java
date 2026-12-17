package com.hcl.jfs27.ticket.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record TicketBatchRequest(@NotEmpty @Size(max = 50) List<@NotNull @Valid Change> changes) {
    public record Change(@NotNull @Positive Long id, @NotNull @PositiveOrZero Long version,
                         @NotNull @Valid TicketUpdateRequest update) {}
}
