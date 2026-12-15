# JFS-27 IT Helpdesk — REST API Integration

## 1. Overview

- Project ID: JFS-27
- Project Title: IT Helpdesk & Service Desk Ticketing
- Domain: IT Operations
- Training Day: 28
- Module: RESTful API Development — Part 1
- Target Microservice: ticket-service

The objective is to expose the existing ticket management business logic through RESTful endpoints using Spring Boot, request and response DTO records, validation and appropriate HTTP status codes.

## 2. Implementation Objectives

- Implement versioned REST endpoints.
- Reuse existing TicketService business logic.
- Separate HTTP request handling from domain logic.
- Introduce request and response DTO records.
- Support ticket creation, retrieval, filtering and partial updates.
- Maintain compatibility with existing project features.
- Validate REST endpoints using Postman.

## 3. Architecture

```text
Postman / Client
       |
       v
TicketRestController
       |
       v
TicketApiService
       |
       v
Existing TicketService
       |
       v
LinkedHashMap<Long, Ticket>
```

The REST controller delegates operations to TicketApiService, which validates incoming data, invokes existing business logic and converts domain entities into response DTOs.

The existing TicketService bean is shared between the new REST API and the Day 26 summary endpoint.

## 4. Source Code Structure

```text
ticket-service/
  src/main/
    java/com/hcl/jfs27/ticket/
      controller/
        TicketRestController.java
      dto/
        TicketCreateRequest.java
        TicketUpdateRequest.java
        TicketResponse.java
      service/
        TicketApiService.java
    resources/
      application.yaml
```

Five new Java source files were introduced, and the existing application configuration was updated.

## 5. Component Responsibilities

| Component | Responsibility |
|---|---|
| TicketRestController | HTTP request mapping and response handling |
| TicketApiService | Validation, business logic integration and DTO mapping |
| TicketCreateRequest | Incoming ticket creation data |
| TicketUpdateRequest | Incoming partial update data |
| TicketResponse | Public ticket response data |
| TicketService | Existing ticket management business logic |
| application.yaml | Application and error response configuration |

## 6. DTO Design

### TicketCreateRequest

Fields:

- title
- description
- category
- priority
- createdBy

The creation request does not allow clients to directly assign ticket IDs or initial ticket status.

### TicketUpdateRequest

Fields:

- status
- priority
- description

Only supplied fields are updated. Unspecified fields retain their existing values.

### TicketResponse

Fields:

- ticketId
- title
- description
- category
- priority
- status
- createdBy
- assignedTo
- closedAt

Internal notes are excluded from the response DTO.

Java records provide concise, immutable data carriers for request and response contracts.

## 7. REST API Endpoints

Base URL:

`http://localhost:8081/api/v1/tickets`

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| GET | /api/v1/tickets | Retrieve all tickets | 200 |
| GET | /api/v1/tickets/{id} | Retrieve ticket by ID | 200 |
| GET | /api/v1/tickets?status=OPEN | Filter tickets by status | 200 |
| GET | /api/v1/tickets?priority=HIGH | Filter tickets by priority | 200 |
| POST | /api/v1/tickets | Create a ticket | 201 |
| PATCH | /api/v1/tickets/{id} | Partially update a ticket | 200 |

Status and priority filters are optional query parameters.

Permanent ticket deletion is intentionally not exposed through the REST API.

## 8. Sample Request and Response

### Create Ticket

POST /api/v1/tickets

Request:

```json
{
    "title": "Unable to connect to WiFi",
    "description": "Office WiFi is not connecting",
    "category": "NETWORK",
    "priority": "HIGH",
    "createdBy": "employee1"
}
```

Response status: 201 Created

Location header:

`/api/v1/tickets/1`

Example response:

```json
{
    "ticketId": 1,
    "title": "Unable to connect to WiFi",
    "description": "Office WiFi is not connecting",
    "category": "NETWORK",
    "priority": "HIGH",
    "status": "OPEN",
    "createdBy": "employee1",
    "assignedTo": "",
    "closedAt": null
}
```

The ticket ID is generated dynamically.

### Update Ticket Status

PATCH /api/v1/tickets/1

```json
{
    "status": "IN_PROGRESS"
}
```

Response status: 200 OK

Other ticket fields remain unchanged.

### Update Ticket Priority

PATCH /api/v1/tickets/1

```json
{
    "priority": "CRITICAL"
}
```

Response status: 200 OK

### Close Ticket

PATCH /api/v1/tickets/1

```json
{
    "status": "CLOSED"
}
```

Response status: 200 OK

The closure timestamp is recorded.

### Reopen Ticket

PATCH /api/v1/tickets/1

```json
{
    "status": "OPEN"
}
```

Response status: 200 OK when reopening is permitted.

The closure timestamp is cleared.

## 9. Business Rules and Validation

- Required creation fields must not be null or blank.
- New tickets receive dynamically generated IDs.
- New tickets initially have OPEN status.
- Supported priorities are LOW, MEDIUM, HIGH and CRITICAL.
- Supported statuses are OPEN, IN_PROGRESS, RESOLVED and CLOSED.
- Invalid status and priority values are rejected.
- Empty update requests are rejected.
- Closing a ticket records the closure timestamp.
- Closed tickets must be reopened before moving to other active statuses.
- Reopening follows the existing three-day business rule.
- Successful reopening clears the closure timestamp.
- Partial updates preserve unspecified fields.
- Nonexistent tickets return a resource-not-found response.

## 10. HTTP Error Handling

| HTTP Status | Scenario |
|---|---|
| 400 Bad Request | Invalid request data |
| 404 Not Found | Ticket does not exist |
| 409 Conflict | Prohibited ticket state transition |

Verified error messages:

- Title is required
- Ticket not found: 999999
- Status must be OPEN, IN_PROGRESS, RESOLVED or CLOSED
- Closed tickets must be reopened first

The application configuration excludes internal stack traces and exception details from HTTP error responses.

## 11. Functional Requirement Mapping

| Requirement | Day 28 Implementation |
|---|---|
| FR1 — Employee raises a ticket | Basic ticket creation implemented; attachments and authentication pending |
| FR2 — Automatic agent assignment | Existing service logic retained; REST creation integration pending |
| FR3 — Update status, priority and notes | Status and priority updates implemented; notes endpoint pending |
| FR4 — SLA tracking | Existing service logic retained; REST integration pending |
| FR5 — Lead reassigns tickets | REST endpoint pending |
| FR6 — Link knowledge base articles | REST endpoint pending |
| FR7 — Reopen within three days | Reopening integrated with existing business logic |
| FR8 — Agent performance metrics | Existing analytics retained; dedicated REST endpoints pending |

## 12. Non-Functional Requirement Mapping

| Requirement | Current Status |
|---|---|
| NFR-P1 — Internal notes privacy | Notes excluded from public ticket DTO; authorization pending |
| NFR-P2 — Paginated ticket list under 500 ms for 100k records | Pagination and large-scale testing pending |
| NFR-P3 — Business-hours SLA calculation | Pending |
| NFR-P4 — Attachment size and type restrictions | Pending |

The observed Postman response times are local functional test measurements, not production performance benchmarks.

## 13. Postman Test Results

Collection: Day 28 - JFS-27 Ticket REST API

| No. | Request | Expected Status | Assertions Passed |
|---:|---|---:|---:|
| 1 | Get All Tickets | 200 | 2 |
| 2 | Create Network Ticket | 201 | 4 |
| 3 | Create Software Ticket | 201 | 4 |
| 4 | Get Ticket By ID | 200 | 3 |
| 5 | Filter By Status | 200 | 3 |
| 6 | Filter By Priority | 200 | 3 |
| 7 | Update Ticket Status | 200 | 3 |
| 8 | Update Ticket Priority | 200 | 3 |
| 9 | Close Ticket | 200 | 3 |
| 10 | Invalid Closed Ticket Transition | 409 | 3 |
| 11 | Reopen Ticket | 200 | 4 |
| 12 | Get Nonexistent Ticket | 404 | 3 |
| 13 | Create Invalid Ticket | 400 | 3 |
| 14 | Update With Invalid Status | 400 | 3 |
| 15 | Existing Ticket Summary | 200 | 3 |
| Total | 15 requests | | 47 |

Collection execution results:

- Passed: 47
- Failed: 0
- Skipped: 0
- Errors: 0
- Average response time: 41 ms
- Total duration: 3.559 seconds

Dynamic collection variables:

- networkTicketId
- softwareTicketId

The variables are populated from successful ticket creation responses, allowing subsequent requests to operate on newly created tickets.

## 14. Backward Compatibility

The existing Day 26 endpoint was verified:

GET /api/tickets/summary

Observed response after individual endpoint testing:

```json
{
    "totalTickets": 2,
    "ticketsByStatus": {
        "OPEN": 2
    },
    "ticketsByPriority": {
        "MEDIUM": 1,
        "CRITICAL": 1
    },
    "storageType": "IN_MEMORY"
}
```

This confirms that both controllers access the shared TicketService storage.

## 15. Regression Testing

| Test Category | Passed | Failed |
|---|---:|---:|
| JFS-27 Postman assertions | 47 | 0 |
| Day 15 feature checks | 18 | 0 |
| Day 16 feature checks | 7 | 0 |
| Day 17 feature checks | 16 | 0 |
| Development profile JUnit tests | 8 | 0 |
| Production profile JUnit tests | 5 | 0 |
| Total project checks | 101 | 0 |

The standalone Books API contributed another 19 successful Postman assertions, resulting in 120 successful checks across Day 28 activities.

The existing Day 15 regression test verified rejection of reopening after the three-day deadline. The expired-window scenario was not directly tested through the HTTP API.

## 16. Maven Build Results

Command:

```powershell
mvn clean package
```

| Reactor Component | Result |
|---|---|
| JFS-27 IT Helpdesk | SUCCESS |
| Auth Service | SUCCESS |
| Ticket Service | SUCCESS |
| Knowledge Base Service | SUCCESS |
| Report Service | SUCCESS |

Build result: BUILD SUCCESS

Total duration: 50.948 seconds.

All 13 existing JUnit tests passed without failures, errors or skipped tests.

## 17. Current Limitations

- Ticket storage is in-memory and is reset on application restart.
- MySQL persistence is not integrated.
- Authentication and role-based authorization are pending.
- Requester identity is supplied as demonstration data.
- Category and requester values are not linked to database foreign keys.
- Automatic assignment and SLA initialization are not triggered by REST ticket creation.
- Pagination is not implemented.
- Full concurrent access safety has not been established.
- Existing priority sorting requires further review for CRITICAL tickets.
- Attachments, comments, knowledge base linking and dedicated reporting endpoints remain pending.

## 18. Deliverables

- TicketRestController.java
- TicketApiService.java
- TicketCreateRequest.java
- TicketUpdateRequest.java
- TicketResponse.java
- Updated application.yaml
- Exported JFS-27 Postman collection
- Technical evidence screenshots
- REST API integration documentation

## 19. Conclusion

Day 28 successfully introduced RESTful API development into the existing JFS-27 ticket-service module.

The implementation demonstrates versioned resource endpoints, request mapping, DTO records, validation, response mapping, Location headers, HTTP status codes and automated Postman testing.

Existing business logic was reused, backward compatibility was verified, and all recorded project regression checks passed.

This implementation provides the foundation for future database persistence, authentication, authorization and additional domain endpoints.