# JFS-27 IT Helpdesk - Validation & Error Handling

## 1. Purpose

Day 30 adds request validation to the existing ticket service on port 8081.
Clients receive field-specific feedback before a write. The existing controller,
service and in-memory ticket model continue to serve the Day 29 endpoints.

## 2. Request contracts

Base URL is http://127.0.0.1:8081/api/v1.

| Endpoint | Rules | Success |
| --- | --- | --- |
| POST /tickets | Nonblank title, description, category and createdBy. Priority required. | 201 |
| PATCH /tickets/{id} | At least one of status, priority or description. Check each supplied field. | 200 |
| POST /tickets/{id}/comments | Nonblank author and content. Parent ticket must exist. | 201 |

Maximum lengths are 255 for title, 100 for category, 150 for createdBy and author,
and 4000 for description and content. These are API limits. The status choices are
OPEN, IN_PROGRESS, RESOLVED and CLOSED. The GET routes for lists, individual tickets
and comments remain available. Invalid status or priority filters return 400.

## 3. Modified files

Paths refer to [ticket-service](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service).
Java sources use the com.hcl.jfs27.ticket package.

| File | Change |
| --- | --- |
| pom.xml | Add spring-boot-starter-validation |
| controller/TicketRestController.java | Trigger @Valid on each of the three request bodies |
| dto/TicketCreateRequest.java | Require all creation fields and constrain text lengths |
| dto/TicketUpdateRequest.java | Allow omitted fields, reject invalid status, priority or blank description |
| dto/CommentCreateRequest.java | Validate author and content together |
| service/TicketApiService.java | Share the priority rule with the DTO validator and retain service checks |

## 4. New files and decisions

- validation/ValidPriority.java declares a reusable constraint.
- validation/PriorityValidator.java checks LOW, MEDIUM, HIGH and CRITICAL after trimming
  and converting to uppercase. Null passes this validator so PATCH can omit priority.
  TicketCreateRequest separately applies @NotNull. Query filters reuse the same allowed values.
- error/ApiExceptionHandler.java uses @RestControllerAdvice to handle errors for the API.
  It sorts field errors by name and avoids returning the rejected payload or stack trace.
- src/test/java/com/hcl/jfs27/ticket/ValidationTests.java exercises MVC binding, validation
  and service behavior through MockMvc.

For example, request 14 supplies three invalid fields. Validation stops the call before
the service updates the ticket. Request 16 reads the same ticket and verifies its original
status, description and priority. The service also checks all proposed changes before applying them.

## 5. Error mapping

| Cause | Response |
| --- | --- |
| MethodArgumentNotValidException | 400 with each invalid field and message |
| HttpMessageNotReadableException | 400 with a body error for missing or unreadable input |
| MethodArgumentTypeMismatchException | 400 with the parameter name, for example id |
| ResponseStatusException | Preserve the service status and reason, including 400 for an empty update, 404 for a missing ticket and 409 for an invalid closed-ticket transition |

The response uses Spring ProblemDetail and an errors extension. For example, an invalid
priority on creation returns 400. Trying to move a closed ticket directly to RESOLVED
returns 409 because it must be reopened first. The existing reopening time limit remains in force.

## 6. Verification and limitations

All 18 ticket JUnit tests and 41 feature regression checks passed. The full Maven build
succeeded. Postman requests 11 through 23 exercise JFS-27. The combined Books and ticket
run passed all 59 assertions. See the [run summary](../evidence/02-postman-collection-run-results.png)
and [captured error responses](../evidence/error-response-samples.json).

The service stores data in memory. PATCH treats an explicit null like an omitted field.
A malformed body can prevent field binding entirely, so the client gets a body-level
message in that case. The handler preserves unexpected server failures for diagnosis.
