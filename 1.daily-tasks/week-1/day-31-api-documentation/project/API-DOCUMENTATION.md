# JFS-27 IT Helpdesk - API Documentation

## 1. Purpose and links

The [ticket service](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service) publishes its
application API using springdoc. Start the Day 31 instance on port 8091 as described in
the [daily README](../README.md). Then open [Swagger UI](http://127.0.0.1:8091/swagger-ui/index.html)
or [the live JSON](http://127.0.0.1:8091/v3/api-docs). The [export](openapi.json) is readable offline.

## 2. Project coverage

| Method | Path | Result | Documented errors |
| --- | --- | --- | --- |
| GET | /api/tickets/welcome | 200 text greeting | No input |
| GET | /api/tickets/config | 200 active service settings | No input |
| GET | /api/tickets/summary | 200 counts grouped by status and priority | No input |
| POST | /api/v1/tickets | 201 new ticket with Location header | 400 invalid body |
| GET | /api/v1/tickets | 200 list with optional status and priority filters | 400 invalid filter |
| GET | /api/v1/tickets/{id} | 200 ticket | 400 invalid ID, 404 missing ticket |
| PATCH | /api/v1/tickets/{id} | 200 updated ticket | 400 invalid input, 404 missing ticket, 409 invalid transition |
| POST | /api/v1/tickets/{id}/comments | 201 public comment | 400 invalid input, 404 missing parent |
| GET | /api/v1/tickets/{id}/comments | 200 list, possibly empty | 400 invalid ID, 404 missing parent |

## 3. How to read and try the examples

Expand POST /api/v1/tickets in Swagger UI. The request example creates a high-priority
VPN ticket. Choose Try it out and Execute. Copy the returned ticketId into the id
parameter for the comment or PATCH operation. IDs depend on the current in-memory data.

Try a PATCH body of `{"priority":"URGENT"}` to see a 400 response. The errors array
identifies priority. A closed ticket must first be reopened before moving to RESOLVED.
That conflict has a separate 409 example. These examples show clients how to distinguish
an invalid field from a valid request that conflicts with the ticket's current state.

## 4. Implementation and files

- pom.xml adds springdoc-openapi-starter-webmvc-ui. application.yaml selects OpenAPI 3.0
  and disables blanket inference of controller advice responses.
- TicketServiceApplication declares the title and version. Its OpenApiCustomizer publishes
  a portable nonblank pattern and keeps the status enum without Java-specific regex flags.
- TicketController describes the three overview operations. TicketRestController describes
  the six versioned operations, filters, identifiers, success responses and relevant errors.
- TicketCreateRequest, TicketUpdateRequest, TicketResponse, CommentCreateRequest and
  CommentResponse carry schema examples. Priority and status examples use canonical uppercase values.
- The new error/ApiProblem.java describes the existing ProblemDetail response for documentation.
  ApiExceptionHandler still handles exceptions. No persistence or service rules changed.
- The new OpenApiTests.java exercises /v3/api-docs through Spring MVC, including request examples,
  the creation response, a validation error, closed-ticket conflicts and overview documentation.

## 5. Scope and limitations

Only ticket-service currently exposes application controllers. The other three Maven
modules have no application endpoints to annotate. Framework management endpoints and
Swagger's own routes are outside the business API. Examples illustrate one possible state.
The service accepts lower-case priorities as well as the canonical values shown in the schema.
The configuration example represents the default profile. Restarting clears in-memory changes.

## 6. Verification

All nine operations included descriptions and examples. The exported OpenAPI 3.0.1
document matched the live endpoint and passed CLI validation. The new MockMvc test
also checks the PATCH description pattern. The full Maven build ran 19 ticket tests
with zero failures, errors or skipped tests. All 41 earlier feature checks passed.

See the [validation results](../evidence/01-openapi-validation.png),
[Swagger UI overview](../evidence/03-jfs27-swagger-ui.png),
[201 and 400 response examples](../evidence/04-swagger-request-response-examples.png)
and [Maven build](../evidence/05-jfs27-maven-build.png).
