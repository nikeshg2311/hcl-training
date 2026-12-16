package com.hcl.jfs27.ticket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;

import com.hcl.jfs27.ticket.service.TicketOverviewService;

import java.util.Map;

@Tag(name = "Service overview")
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketOverviewService overviewService;

    public TicketController(
            TicketOverviewService overviewService) {

        this.overviewService = overviewService;
    }

    @Operation(summary = "Read the welcome message",
            description = "Check the service greeting without creating a ticket.")
    @ApiResponse(responseCode = "200", description = "Plain text greeting",
            content = @Content(mediaType = "text/plain",
                    schema = @Schema(type = "string"),
                    examples = @ExampleObject(value = "Welcome to JFS-27 IT Helpdesk Ticket Service!")))
    @GetMapping("/welcome")
    public String welcome() {

        return "Welcome to JFS-27 IT Helpdesk Ticket Service!";
    }

    @Operation(summary = "Read service configuration",
            description = "Inspect ticket limits, SLA hours and notification settings for the active profile.")
    @ApiResponse(responseCode = "200", description = "Current configuration",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(type = "object"),
                    examples = @ExampleObject(value = "{\"serviceName\":\"JFS-27 Ticket Service\",\"maxTickets\":100,\"slaTargetHours\":24,\"notificationsEnabled\":false}")))
    @GetMapping("/config")
    public Map<String, Object> getConfiguration() {

        return overviewService.getConfiguration();
    }

    @Operation(summary = "Read ticket totals",
            description = "Count tickets by status and priority in the current in-memory store.")
    @ApiResponse(responseCode = "200", description = "Current ticket counts",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(type = "object"),
                    examples = @ExampleObject(value = "{\"totalTickets\":1,\"ticketsByStatus\":{\"OPEN\":1},\"ticketsByPriority\":{\"HIGH\":1},\"storageType\":\"IN_MEMORY\"}")))
    @GetMapping("/summary")
    public Map<String, Object> getTicketSummary() {

        return overviewService.getTicketSummary();
    }
}
