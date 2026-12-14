# JFS-27 IT Helpdesk - API Request and Response Specifications

## 1. Objective

Define representative HTTP requests, JSON responses, validation rules and expected status codes for the proposed JFS-27 REST API.

These examples supplement JFS27-API-DESIGN.md.

All identifiers, timestamps, credentials and response values are illustrative training data. These examples are design contracts, not actual runtime responses.

## 2. Common API Conventions

Base path: /api/v1

Protected request headers:

    Authorization: Bearer <access-token>
    Content-Type: application/json
    Accept: application/json

GET requests do not require a JSON request body.

Attachment uploads use multipart/form-data.

Timestamps use ISO 8601 format with an explicit time zone.

Authentication determines the requesting user's identity and permissions.

## 3. API Example 01 - User Authentication

Service: auth-service

Endpoint:

    POST /api/v1/auth/tokens

Request:

    {
      "email": "employee1@example.com",
      "password": "<password>"
    }

Response:

    HTTP/1.1 200 OK
    Cache-Control: no-store

    {
      "accessToken": "<access-token>",
      "tokenType": "Bearer",
      "expiresIn": 3600,
      "role": "EMPLOYEE"
    }

Validation and business rules:

- Email and password are required.
- Invalid credentials return 401.
- Inactive accounts cannot receive new tokens.
- Passwords must never appear in responses.
- Secret access tokens must never appear in URLs.   
- Token expiry of 3600 seconds is an illustrative design decision.

## 4. API Example 02 - Ticket Creation and Automatic Assignment

Service: ticket-service

Functional requirements: FR1, FR2, FR4

Endpoint:

    POST /api/v1/tickets

Request:

    {
      "title": "Laptop unable to connect to Wi-Fi",
      "description": "The office laptop cannot connect to the network.",
      "categoryId": 3,
      "priority": "HIGH"
    }

Response:

    HTTP/1.1 201 Created
    Location: /api/v1/tickets/101

    {
      "ticketId": 101,
      "requesterId": 201,
      "title": "Laptop unable to connect to Wi-Fi",
      "description": "The office laptop cannot connect to the network.",
      "categoryId": 3,
      "groupId": 3,
      "priority": "HIGH",
      "status": "OPEN",
      "assignedAgentId": 103,
      "createdAt": "2026-12-14T10:00:00+05:30"
    }

Business rules:

- The requester ID is obtained from authentication.
- The title and description must not be blank.
- The category must exist.
- Priority must be LOW, MEDIUM, HIGH or CRITICAL.
- The server determines the support group.
- The system automatically selects an eligible agent.
- SLA tracking is initialized during ticket creation.
- If no eligible agent exists, assignedAgentId is null.
- Screenshots are uploaded through the separate attachment endpoint.

Possible errors: 400, 401, 403, 404, 409, 422 and 500.

## 5. API Example 03 - Paginated Ticket Listing

Service: ticket-service

Non-functional requirement: NFR-P2

Endpoint:

    GET /api/v1/tickets?status=OPEN&page=0&size=20&sort=createdAt,desc

Response:

    HTTP/1.1 200 OK

    {
      "content": [
        {
          "ticketId": 101,
          "title": "Laptop unable to connect to Wi-Fi",
          "priority": "HIGH",
          "status": "OPEN",
          "assignedAgentId": 103,
          "createdAt": "2026-12-14T10:00:00+05:30"
        }
      ],
      "page": 0,
      "size": 20,
      "totalElements": 1,
      "totalPages": 1
    }

Business rules:

- Employees can retrieve only their own tickets.
- Agents retrieve tickets within their authorized scope.
- Team leads retrieve tickets within managed support groups.
- Default page size is 20.
- Maximum page size is 100.
- Invalid pagination parameters return 400.
- Empty results return 200 with an empty content array.
- Internal notes must not appear in requester responses.
- The 100,000-record performance requirement remains untested.

## 6. API Example 04 - Ticket Status and Priority Update

Service: ticket-service

Functional requirement: FR3

Endpoint:

    PATCH /api/v1/tickets/101

Request:

    {
      "status": "IN_PROGRESS",
      "priority": "CRITICAL"
    }

Response:

    HTTP/1.1 200 OK

    {
      "ticketId": 101,
      "status": "IN_PROGRESS",
      "priority": "CRITICAL",
      "updatedAt": "2026-12-14T10:15:00+05:30"
    }

Business rules:

- Only permitted fields are modified.
- The agent must be authorized to update the ticket.
- Valid statuses are OPEN, IN_PROGRESS, RESOLVED and CLOSED.
- Invalid field values return 422.
- Conflicting status transitions return 409.
- Unauthorized field modifications return 403.
- The server manages timestamps and audit information.

## 7. API Example 05 - Public Comment

Service: ticket-service

Functional requirement: FR3

Endpoint:

    POST /api/v1/tickets/101/comments

Request:

    {
      "content": "The network adapter has been checked.",
      "isInternal": false
    }

Response:

    HTTP/1.1 201 Created
    Location: /api/v1/tickets/101/comments/501

    {
      "commentId": 501,
      "ticketId": 101,
      "authorId": 103,
      "content": "The network adapter has been checked.",
      "isInternal": false,
      "createdAt": "2026-12-14T10:20:00+05:30"
    }

Business rules:

- Comment content must not be blank.
- Author identity is obtained from authentication.
- Public comments are visible to authorized ticket participants.
- Employees can create public comments on their own tickets.
- Unauthorized ticket access returns 403.
- Missing tickets return 404.
## 8. API Example 06 - Internal Note

Service: ticket-service

Requirements: FR3, NFR-P1

Endpoint:

    POST /api/v1/tickets/101/comments

Request:

    {
      "content": "Investigating a possible network configuration issue.",
      "isInternal": true
    }

Response:

    HTTP/1.1 201 Created
    Location: /api/v1/tickets/101/comments/502

    {
      "commentId": 502,
      "ticketId": 101,
      "authorId": 103,
      "content": "Investigating a possible network configuration issue.",
      "isInternal": true,
      "createdAt": "2026-12-14T10:25:00+05:30"
    }

Business rules:

- Only authorized support personnel can create internal notes.
- Employees attempting to create internal notes receive 403 Forbidden.
- Internal notes must never be visible to the ticket requester.
- Requester restrictions take precedence over support roles.
- Internal notes must be filtered on the server, not merely hidden in the frontend.

When the requester accesses:

    GET /api/v1/tickets/101/comments

The response contains authorized public comments only.

## 9. API Example 07 - Screenshot Attachment

Service: ticket-service

Requirements: FR1, NFR-P4

Endpoint:

    POST /api/v1/tickets/101/attachments

Request headers:

    Authorization: Bearer <access-token>
    Content-Type: multipart/form-data; boundary=<generated-boundary>

Multipart form field:

    file: wifi-error.png

Response:

    HTTP/1.1 201 Created
    Location: /api/v1/tickets/101/attachments/701

    {
      "attachmentId": 701,
      "ticketId": 101,
      "fileName": "wifi-error.png",
      "contentType": "image/png",
      "sizeBytes": 245760,
      "uploadedBy": 201,
      "uploadedAt": "2026-12-14T10:05:00+05:30"
    }

Business rules:

- The ticket must exist.
- The uploader must have permission to access the ticket.
- Proposed maximum file size is 5 MiB (5242880 bytes).
- Proposed supported formats are PNG and JPEG.
- File content must be validated rather than trusting the extension alone.
- Oversized files return 413 Content Too Large.
- Unsupported file types return 415 Unsupported Media Type.
- Unauthorized uploads return 403 Forbidden.
- Attachment storage and metadata persistence remain implementation tasks.

## 10. API Example 08 - Ticket Reassignment

Service: ticket-service

Functional requirement: FR5

Endpoint:

    POST /api/v1/tickets/101/assignments

Request:

    {
      "agentId": 104,
      "reason": "Previous agent unavailable"
    }

Response:

    HTTP/1.1 201 Created
    Location: /api/v1/tickets/101/assignments/801

    {
      "assignmentId": 801,
      "ticketId": 101,
      "previousAgentId": 103,
      "agentId": 104,
      "assignedAt": "2026-12-14T10:30:00+05:30",
      "active": true
    }

Business rules:

- Only authorized team leads and administrators can reassign tickets.
- Team leads are restricted to their managed support groups.
- The new agent must be active and belong to the relevant support group.
- The previous assignment must be closed.
- The new assignment must be created in the same database transaction.
- A ticket must have at most one active assignment.
- Invalid agent eligibility returns 422.
- Conflicting assignment state returns 409.
- If reassignment fails, the transaction must roll back.

The example assumes agent 104 is an eligible member of the relevant support group.

## 11. API Example 09 - SLA Breach Tracking

Service: ticket-service

Requirements: FR4, NFR-P3

Endpoint:

    GET /api/v1/tickets/101/sla-events

Response:

    HTTP/1.1 200 OK

    {
      "ticketId": 101,
      "events": [
        {
          "eventId": 901,
          "eventType": "RESPONSE",
          "dueAt": "2026-12-14T11:00:00+05:30",
          "occurredAt": "2026-12-14T10:20:00+05:30",
          "breached": false
        },
        {
          "eventId": 902,
          "eventType": "RESOLUTION",
          "dueAt": "2026-12-14T14:00:00+05:30",
          "occurredAt": null,
          "breached": true
        }
      ]
    }

This illustrative response assumes retrieval at 15:00 on the same day, while the ticket remains unresolved.

Business rules:

- Response and resolution deadlines are tracked independently.
- Non-working hours must be excluded from deadline calculations.
- Holidays and time zones must be considered.
- An incomplete event becomes overdue when its deadline passes.
- Breach flags are maintained through server-side processing.
- GET requests must not modify SLA state.
- Only authorized support personnel can retrieve detailed SLA events.

Illustrative business-hour calculation:

- Working hours: Monday to Friday, 09:00 to 17:00.
- Ticket created: Monday at 16:00.
- Resolution target: four working hours.
- Monday contributes one working hour.
- Tuesday contributes the remaining three working hours.
- Resolution deadline: Tuesday at 12:00.

This example assumes no intervening holidays.

Business calendar configuration and SLA calculation are proposed functionality and have not been implemented during Day 27.

## 12. API Example 10 - Knowledge Base Search

Service: kb-service

Endpoint:

    GET /api/v1/kb?q=wifi&page=0&size=20

Response:

    HTTP/1.1 200 OK

    {
      "content": [
        {
          "articleId": 5,
          "title": "Troubleshooting Wi-Fi Connectivity",
          "status": "PUBLISHED"
        },
        {
          "articleId": 8,
          "title": "Resetting Wireless Network Settings",
          "status": "PUBLISHED"
        }
      ],
      "page": 0,
      "size": 20,
      "totalElements": 2,
      "totalPages": 1
    }

Business rules:

- The original catalog search endpoint is retained.
- The canonical knowledge base collection is /api/v1/kb-articles.
- Employees can retrieve published articles only.
- Draft articles are restricted to authorized support personnel.
- Search results must respect authorization before pagination.
- No matching articles return 200 with an empty content array.
- Invalid query parameters return 400.
- Search requests must not modify article data.
## 13. API Example 11 - Knowledge Base Article Linking

Service: ticket-service

Functional requirement: FR6

Endpoint:

    PUT /api/v1/tickets/101/kb-articles/5

Request body: Not required.

First successful response:

    HTTP/1.1 201 Created
    Location: /api/v1/tickets/101/kb-articles/5

    {
      "ticketId": 101,
      "articleId": 5,
      "linkedAt": "2026-12-14T15:10:00+05:30"
    }

Repeated identical request:

    HTTP/1.1 204 No Content

Business rules:

- The ticket and article must exist.
- The agent must be authorized to access the ticket.
- Only eligible published articles may be linked.
- Duplicate ticket-article relationships must not be created.
- PUT is idempotent because repeated requests produce the same intended resource state.
- Removing a link must not delete the original article.
- Missing resources return 404.
- Unauthorized linking returns 403.
- Service-to-service validation remains an implementation task.

## 14. API Example 12 - Ticket Reopening

Service: ticket-service

Functional requirement: FR7

Endpoint:

    PATCH /api/v1/tickets/101

Request:

    {
      "status": "OPEN"
    }

Response:

    HTTP/1.1 200 OK

    {
      "ticketId": 101,
      "status": "OPEN",
      "updatedAt": "2026-12-16T10:00:00+05:30",
      "closedAt": null
    }

Business rules:

- Only the authorized requester may use the employee reopening workflow.
- The ticket must currently be CLOSED.
- Reopening is permitted within three days of closure.
- This example assumes the ticket was closed on December 14 at 16:00.
- The proposed reopening window is 72 elapsed hours.
- Reopening after the permitted window returns 409 Conflict.
- Unauthorized reopening returns 403.
- Previous closure history must be preserved for auditing.
- SLA handling after reopening requires a defined business policy.

## 15. API Example 13 - Ticket Merging

Service: ticket-service

Endpoint:

    POST /api/v1/tickets/101/merges

Request:

    {
      "sourceTicketId": 102,
      "reason": "Duplicate Wi-Fi connectivity issue"
    }

Response:

    HTTP/1.1 201 Created
    Location: /api/v1/tickets/101/merges/1001

    {
      "mergeId": 1001,
      "targetTicketId": 101,
      "sourceTicketId": 102,
      "mergedBy": 2,
      "mergedAt": "2026-12-14T15:20:00+05:30"
    }

Business rules:

- Only authorized team leads and administrators can merge tickets.
- Both tickets must exist.
- A ticket cannot be merged with itself.
- Circular merge relationships must be prevented.
- Repeated conflicting merges return 409.
- Source ticket history must be preserved.
- Internal notes must remain protected after merging.
- Merge operations must be atomic.
- Merge metadata requires a future database schema extension.

This example represents an independent illustrative scenario.

## 16. API Example 14 - CSAT Feedback

Service: ticket-service

Endpoint:

    POST /api/v1/tickets/101/csat-responses

Request:

    {
      "rating": 5,
      "feedback": "The support agent resolved my issue quickly."
    }

Response:

    HTTP/1.1 201 Created
    Location: /api/v1/tickets/101/csat-responses/1101

    {
      "csatId": 1101,
      "ticketId": 101,
      "rating": 5,
      "feedback": "The support agent resolved my issue quickly.",
      "submittedAt": "2026-12-14T16:30:00+05:30"
    }

Business rules:

- CSAT stands for Customer Satisfaction.
- Only the authorized ticket requester can submit feedback.
- The ticket must be eligible and CLOSED.
- Rating must be an integer between 1 and 5.
- Invalid ratings return 422.
- Duplicate submissions return 409.
- Only one CSAT response is permitted per ticket.
- Feedback must not be exposed to unauthorized users.

## 17. API Example 15 - Agent Performance Report

Service: report-service

Functional requirement: FR8

Endpoint:

    GET /api/v1/reports/agent-performance?groupId=3&from=2026-12-01&to=2026-12-14&page=0&size=20

Response:

    HTTP/1.1 200 OK

    {
      "content": [
        {
          "agentId": 103,
          "agentName": "Agent 103",
          "resolvedTickets": 20,
          "slaBreaches": 1,
          "meanResolutionMinutes": 120,
          "averageCsat": 4.5
        },
        {
          "agentId": 104,
          "agentName": "Agent 104",
          "resolvedTickets": 16,
          "slaBreaches": 2,
          "meanResolutionMinutes": 180,
          "averageCsat": 4.2
        }
      ],
      "page": 0,
      "size": 20,
      "totalElements": 2,
      "totalPages": 1
    }

Business rules:

- Team leads can retrieve metrics only for managed groups.
- Administrators can retrieve organization-wide metrics.
- MTTR stands for Mean Time To Resolution.
- MTTR uses eligible completed tickets within the reporting period.
- SLA breach counts must follow a defined event-counting policy.
- CSAT averages use eligible submitted ratings.
- Invalid date ranges return 400.
- Unauthorized group access returns 403.
- Empty datasets return zero counts and null averages where applicable.
- GET requests must not modify reporting data.

All report values are illustrative and are not actual database query results.
## 18. Common Error Response Structure

All service modules should follow a consistent error response structure.

Example:

    {
      "timestamp": "2026-12-14T10:00:00+05:30",
      "status": 422,
      "error": "Unprocessable Content",
      "code": "VALIDATION_FAILED",
      "message": "Request validation failed",
      "path": "/api/v1/tickets",
      "fieldErrors": [
        {
          "field": "title",
          "message": "Title must not be blank"
        }
      ]
    }

The fieldErrors array is optional and is included when field-level validation fails.

## 19. Common Error Scenarios

| Status | Error Code | Example Scenario |
|---|---|---|
| 400 | BAD_REQUEST | Malformed JSON or invalid pagination |
| 401 | UNAUTHORIZED | Missing or invalid access token |
| 403 | ACCESS_DENIED | Employee attempts to create an internal note |
| 404 | RESOURCE_NOT_FOUND | Requested ticket does not exist |
| 409 | RESOURCE_CONFLICT | Duplicate CSAT submission |
| 413 | FILE_TOO_LARGE | Screenshot exceeds the configured size limit |
| 415 | UNSUPPORTED_MEDIA_TYPE | Unsupported attachment format |
| 422 | VALIDATION_FAILED | Invalid priority or blank ticket title |
| 500 | INTERNAL_SERVER_ERROR | Unexpected server failure |

### Example A - 401 Unauthorized

    HTTP/1.1 401 Unauthorized
    WWW-Authenticate: Bearer

    {
      "status": 401,
      "code": "UNAUTHORIZED",
      "message": "Authentication is required",
      "path": "/api/v1/tickets"
    }

### Example B - 403 Forbidden

    HTTP/1.1 403 Forbidden

    {
      "status": 403,
      "code": "ACCESS_DENIED",
      "message": "You are not permitted to create internal notes",
      "path": "/api/v1/tickets/101/comments"
    }

### Example C - 404 Not Found

    HTTP/1.1 404 Not Found

    {
      "status": 404,
      "code": "RESOURCE_NOT_FOUND",
      "message": "Ticket not found",
      "path": "/api/v1/tickets/99999"
    }

### Example D - 409 Conflict

    HTTP/1.1 409 Conflict

    {
      "status": 409,
      "code": "RESOURCE_CONFLICT",
      "message": "Feedback has already been submitted for this ticket",
      "path": "/api/v1/tickets/101/csat-responses"
    }

### Example E - 500 Internal Server Error

    HTTP/1.1 500 Internal Server Error

    {
      "status": 500,
      "code": "INTERNAL_SERVER_ERROR",
      "message": "An unexpected error occurred",
      "path": "/api/v1/tickets"
    }

The shortened examples focus on the status, application error code, message and request path.

## 20. Error Handling and Security Rules

- Error responses must not expose passwords or access tokens.
- Database credentials and SQL statements must not appear in client responses.
- Internal Java stack traces must not be returned to clients.
- Detailed technical errors should be recorded securely in server logs.
- Authentication and authorization must be enforced on the server.
- Validation failures must provide meaningful messages.
- Sensitive ticket information must not appear in unauthorized error responses.
- Successful 204 responses must not contain a response body.
- Unexpected server failures must not be incorrectly reported as successful responses.

Spring Boot exception handling using RestControllerAdvice and ExceptionHandler is planned for the implementation phase.

## 21. HATEOAS Awareness

HATEOAS stands for Hypermedia as the Engine of Application State.

It allows API responses to include links to related resources and permitted operations.

Illustrative ticket response:

    {
      "ticketId": 101,
      "title": "Laptop unable to connect to Wi-Fi",
      "status": "IN_PROGRESS",
      "_links": {
        "self": {
          "href": "/api/v1/tickets/101"
        },
        "comments": {
          "href": "/api/v1/tickets/101/comments"
        },
        "attachments": {
          "href": "/api/v1/tickets/101/attachments"
        },
        "knowledgeBaseArticles": {
          "href": "/api/v1/tickets/101/kb-articles"
        }
      }
    }

Hypermedia links should respect resource visibility and user permissions.

HATEOAS is included for conceptual awareness. Full hypermedia support is not implemented during Day 27.

## 22. Conclusion

This document defines 15 representative API request and response examples, common error structures, security rules and HATEOAS awareness for the proposed JFS-27 REST API.

The examples establish expected API contracts for subsequent Spring Boot implementation and testing.

All examples are illustrative design specifications and have not been executed against a running application.