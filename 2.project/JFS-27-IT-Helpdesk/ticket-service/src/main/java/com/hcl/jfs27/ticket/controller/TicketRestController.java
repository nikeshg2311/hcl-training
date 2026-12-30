package com.hcl.jfs27.ticket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import com.hcl.jfs27.ticket.error.ApiProblem;

import com.hcl.jfs27.ticket.dto.TicketCreateRequest;
import com.hcl.jfs27.ticket.dto.TicketUpdateRequest;
import com.hcl.jfs27.ticket.dto.TicketResponse;
import com.hcl.jfs27.ticket.dto.CommentCreateRequest;
import com.hcl.jfs27.ticket.dto.CommentResponse;
import com.hcl.jfs27.ticket.service.TicketApiService;

import jakarta.validation.Valid;
import com.hcl.jfs27.ticket.dto.TicketBatchRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Tag(name = "Tickets and public comments")
@RestController
@RequestMapping("/api/v1/tickets")
public class TicketRestController {

    private final TicketApiService ticketApiService;

    public TicketRestController(
            TicketApiService ticketApiService) {

        this.ticketApiService = ticketApiService;
    }

    // 1. Create a new ticket
    @Operation(summary = "Create a ticket",
            description = "Open an unassigned ticket. Priority is trimmed and normalized to uppercase.")
    @ApiResponse(responseCode = "201", description = "Ticket created. Location contains the new URI.",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Request validation failed","errors":[{"field":"priority","message":"must be LOW, MEDIUM, HIGH or CRITICAL"}]}
                            """)))
    @PostMapping(
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            },
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody TicketCreateRequest request, java.security.Principal principal) {

        TicketResponse response =
                ticketApiService.createTicket(new TicketCreateRequest(request.title(), request.description(),
                        request.category(), request.priority(), principal.getName()), principal.getName());

        URI location = URI.create(
                "/api/v1/tickets/" + response.ticketId());

        return ResponseEntity
                .created(location)
                .body(response);
    }

    // 2. Retrieve all tickets with optional filters
    @Operation(summary = "List tickets",
            description = "Filter by status and priority, then sort and page. Default order is ascending ticket ID. "
                    + "Supply page or size to enable pagination. Omit both to return all matches.")
    @ApiResponse(responseCode = "200", description = "Matching tickets, possibly an empty list",
            headers = @io.swagger.v3.oas.annotations.headers.Header(name = "X-Total-Count",
                    description = "Filtered count before pagination", schema = @Schema(type = "integer", format = "int64")),
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid filter or pagination parameter",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Priority must be LOW, MEDIUM, HIGH or CRITICAL","errors":[{"field":"request","message":"Priority must be LOW, MEDIUM, HIGH or CRITICAL"}]}
                            """)))
    @GetMapping(
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<List<TicketResponse>> getAllTickets(
            @Parameter(description = "Ticket status", example = "OPEN")
            @RequestParam(name = "status", required = false)
            String status,

            @Parameter(description = "Ticket priority", example = "HIGH")
            @RequestParam(name = "priority", required = false)
            String priority,

            @Parameter(description = "Zero-based page index, defaults to 0 when size is supplied",
                    schema = @Schema(minimum = "0"))
            @RequestParam(name = "page", required = false) Integer page,

            @Parameter(description = "Tickets per page, defaults to 20 when page is supplied",
                    schema = @Schema(minimum = "1", maximum = "100"))
            @RequestParam(name = "size", required = false) Integer size,

            @Parameter(description = "id, title, priority, status or createdAt followed by asc or desc")
            @RequestParam(name = "sort", defaultValue = "id,asc") String sort) {
        var results = ticketApiService.getAllTickets(status, priority, ListOptions.parse(page, size, sort));
        return ResponseEntity.ok().header("X-Total-Count", Long.toString(results.getTotalElements()))
                .body(results.getContent());
    }

    // 3. Retrieve a specific ticket
    @Operation(summary = "Find a ticket",
            description = "Use the ticketId returned by the create operation.")
    @ApiResponse(responseCode = "200", description = "Ticket details",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid path parameter",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Invalid request parameter","errors":[{"field":"id","message":"Invalid value for this parameter"}]}
                            """)))
    @ApiResponse(responseCode = "404", description = "Ticket not found",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":404,"title":"Not Found","detail":"Ticket not found: 999","errors":[]}
                            """)))
    @GetMapping(
            value = "/{id}",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<TicketResponse> getTicketById(
            @Parameter(description = "Ticket ID", example = "1", schema = @Schema(minimum = "1"))
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                ticketApiService.getTicketById(id));
    }

    // 4. Partially update a ticket
    @Operation(summary = "Edit a ticket",
            description = "Change at least one field. Reopen a closed ticket within three days by setting status to OPEN.")
    @ApiResponse(responseCode = "200", description = "Updated ticket",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Request validation failed","errors":[{"field":"priority","message":"must be LOW, MEDIUM, HIGH or CRITICAL"}]}
                            """)))
    @ApiResponse(responseCode = "404", description = "Ticket not found",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":404,"title":"Not Found","detail":"Ticket not found: 999","errors":[]}
                            """)))
    @ApiResponse(responseCode = "409", description = "Closed ticket transition or stale version rejected",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":409,"title":"Conflict","detail":"Closed tickets must be reopened first","errors":[]}
                            """)))
    @PatchMapping(
            value = "/{id}",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            },
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<TicketResponse> updateTicket(
            @Parameter(description = "Ticket ID", example = "1", schema = @Schema(minimum = "1"))
            @PathVariable("id") Long id,
            @Parameter(description = "Version returned by GET. A stale value returns 409.", schema = @Schema(minimum = "0"))
            @RequestParam(name = "version", required = false) Long version,
            @Valid @RequestBody TicketUpdateRequest request) {

        return ResponseEntity.ok(
                ticketApiService.updateTicket(id, request, version));
    }

    @Operation(summary = "Apply versioned ticket changes in one transaction",
            description = "Any missing ticket, invalid change or version conflict rolls back the batch.")
    @ApiResponse(responseCode = "200", description = "Updated tickets", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid changes", content = @Content(
            mediaType = "application/problem+json", schema = @Schema(implementation = ApiProblem.class)))
    @ApiResponse(responseCode = "404", description = "Unknown ticket", content = @Content(
            mediaType = "application/problem+json", schema = @Schema(implementation = ApiProblem.class)))
    @ApiResponse(responseCode = "409", description = "Version or status conflict", content = @Content(
            mediaType = "application/problem+json", schema = @Schema(implementation = ApiProblem.class)))
    @PostMapping("/batch")
    public List<TicketResponse> updateBatch(@Valid @RequestBody TicketBatchRequest request) {
        return ticketApiService.updateBatch(request);
    }

    // 5. Add a public comment to a ticket
    @Operation(summary = "Add a public comment",
            description = "Attach an author and message to an existing ticket.")
    @ApiResponse(responseCode = "201", description = "Comment added",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Request validation failed","errors":[{"field":"content","message":"must not be blank"}]}
                            """)))
    @ApiResponse(responseCode = "404", description = "Ticket not found",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":404,"title":"Not Found","detail":"Ticket not found: 999","errors":[]}
                            """)))
    @PostMapping(
            value = "/{id}/comments",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            },
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<CommentResponse> addComment(
            @Parameter(description = "Ticket ID", example = "1", schema = @Schema(minimum = "1"))
            @PathVariable("id") Long id,
            @Valid @RequestBody CommentCreateRequest request, java.security.Principal principal) {

        CommentResponse response =
                ticketApiService.addComment(id, new CommentCreateRequest(principal.getName(), request.content()));

        return ResponseEntity
                .status(201)
                .body(response);
    }

    // 6. Retrieve all public comments for a ticket
    @Operation(summary = "List public comments",
            description = "Read the public conversation for one ticket in insertion order.")
    @ApiResponse(responseCode = "200", description = "Comments or an empty list",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid path parameter",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":400,"title":"Bad Request","detail":"Invalid request parameter","errors":[{"field":"id","message":"Invalid value for this parameter"}]}
                            """)))
    @ApiResponse(responseCode = "404", description = "Ticket not found",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class),
                    examples = @ExampleObject(value = """
                            {"status":404,"title":"Not Found","detail":"Ticket not found: 999","errors":[]}
                            """)))
    @GetMapping(
            value = "/{id}/comments",
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE
            }
    )
    public ResponseEntity<List<CommentResponse>> getComments(
            @Parameter(description = "Ticket ID", example = "1", schema = @Schema(minimum = "1"))
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                ticketApiService.getComments(id));
    }
}
