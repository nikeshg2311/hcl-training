# Day 27 - REST Design Principles

## 1. Training Overview

- Week: 5
- Sprint: 3
- Module: 6
- Topic: REST Design Principles
- Project: JFS-27 IT Helpdesk & Service Desk Ticketing

## 2. Learning Objectives

- Understand REST architecture and resource-oriented API design.
- Understand HTTP methods and status codes.
- Differentiate safe and idempotent operations.
- Apply resource naming, nesting and API versioning.
- Understand stateless communication.
- Design consistent request and response contracts.
- Understand HATEOAS.
- Apply REST design principles to the JFS-27 project.

## 3. Concepts Learned

### HTTP Methods

| Method | Purpose | Safe | Idempotent |
|---|---|---|---|
| GET | Retrieve resources | Yes | Yes |
| POST | Create resources or submit data | No | Not guaranteed |
| PUT | Replace or create a resource at a known URL | No | Yes |
| PATCH | Partially update a resource | No | Not guaranteed |
| DELETE | Remove a resource | No | Yes |

### HTTP Status Codes

| Code | Meaning |
|---|---|
| 200 | OK |
| 201 | Created |
| 204 | No Content |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 413 | Content Too Large |
| 415 | Unsupported Media Type |
| 422 | Unprocessable Content |
| 500 | Internal Server Error |

### REST Design Standards

- Use resource-oriented nouns instead of action-based URLs.
- Prefer plural names for resource collections.
- Use lowercase and hyphen-separated resource names.
- Maintain consistent API versioning using /api/v1.
- Nest related resources where appropriate.
- Use query parameters for filtering, sorting and pagination.
- Avoid modifying business state through GET requests.
- Return appropriate HTTP status codes.
- Maintain stateless request processing.
- Enforce authentication and authorization on the server.
- Use consistent JSON error responses.

## 4. Daily Hands-On Activities

### Activity 1 - School Library REST API Design

Designed 25 REST API operations for a school library management system.

Resources covered:

| Resource | Operations |
|---|---:|
| Books | 6 |
| Students | 5 |
| Loans | 5 |
| Reservations | 4 |
| Categories | 5 |
| Total | 25 |

The design includes HTTP methods, resource URLs, request parameters, responses, status codes and business rules.

File: [School Library API Design](daily-hands-on/school-library-api-design.md)

### Activity 2 - Bad Endpoint Review

Reviewed and corrected 10 poorly designed REST endpoints.

Representative corrections:

| Incorrect Endpoint | Corrected Endpoint |
|---|---|
| GET /deleteBook?id=5 | DELETE /api/v1/books/5 |
| GET /getAllBooks | GET /api/v1/books |
| POST /addBook | POST /api/v1/books |
| POST /updateBook/101 | PUT /api/v1/books/101 |
| PUT /changeBookTitle/101 | PATCH /api/v1/books/101 |

The corrections address improper HTTP methods, action-based naming, missing versioning and incorrect resource representation.

File: [Bad Endpoint Review](daily-hands-on/bad-endpoint-review.md)

## 5. Project Implementation Activity - JFS-27 API Design

Designed a comprehensive REST API specification for the IT Helpdesk & Service Desk Ticketing project.

The design supports four user roles:

- Admin
- Agent
- Team Lead
- Employee

### Service Modules

| Service | Responsibility |
|---|---|
| auth-service | Authentication and user management |
| ticket-service | Tickets, assignments, comments, attachments, SLA and CSAT |
| kb-service | Knowledge base article management |
| report-service | Agent performance and operational analytics |

The existing four-module Maven architecture is retained. Reporting remains in report-service, although the original project catalog associates reporting with kb-service.

### API Operation Distribution

| API Group | Operations |
|---|---:|
| Authentication and users | 5 |
| Tickets | 5 |
| Comments and attachments | 6 |
| Categories and support groups | 9 |
| Assignments and SLA | 7 |
| Knowledge base | 6 |
| Ticket knowledge base links | 3 |
| CSAT surveys | 2 |
| Reports | 6 |
| Total | 49 |

### HTTP Method Distribution

| Method | Operations |
|---|---:|
| GET | 25 |
| POST | 12 |
| PUT | 3 |
| PATCH | 6 |
| DELETE | 3 |
| Total | 49 |

### Original Sample Endpoints

All four original project sample endpoints are retained:

- POST /api/v1/tickets
- PATCH /api/v1/tickets/{id}
- POST /api/v1/tickets/{id}/comments
- GET /api/v1/kb?q=

The original KB search endpoint is retained for compatibility, while /api/v1/kb-articles is the canonical article collection.

File: [JFS-27 API Design](project/JFS27-API-DESIGN.md)

## 6. Functional Requirement Coverage

| Requirement | API Design Coverage |
|---|---|
| FR1 | Employee ticket creation and screenshot attachment |
| FR2 | Automatic round-robin agent assignment |
| FR3 | Ticket status, priority and notes |
| FR4 | SLA tracking and breach reporting |
| FR5 | Team lead reassignment |
| FR6 | Knowledge base article linking |
| FR7 | Ticket reopening within three days |
| FR8 | Agent performance reporting |

Design coverage: 8/8 functional requirements.

## 7. Non-Functional Requirement Coverage

| Requirement | Proposed Design Control |
|---|---|
| NFR-P1 | Server-side filtering of internal notes |
| NFR-P2 | Pagination and indexed ticket queries for 100,000 records |
| NFR-P3 | SLA calculation excluding non-working hours |
| NFR-P4 | Attachment size and content validation |

Design coverage: 4/4 non-functional requirements.

Runtime enforcement and performance benchmarking remain pending.

## 8. Request and Response Specifications

Documented 15 representative API examples:

1. User authentication
2. Ticket creation and automatic assignment
3. Paginated ticket listing
4. Ticket status and priority update
5. Public comment
6. Internal note
7. Screenshot attachment
8. Ticket reassignment
9. SLA breach tracking
10. Knowledge base search
11. Knowledge base article linking
12. Ticket reopening
13. Ticket merging
14. CSAT feedback
15. Agent performance report

Additional documentation includes common JSON error structures, five detailed error response examples, security rules and HATEOAS awareness.

File: [API Request and Response Specifications](project/API-REQUEST-RESPONSE.md)

## 9. Important Design Decisions

- Authentication returns 200 OK with Cache-Control: no-store.
- Newly created business resources return 201 Created.
- Successful operations without response bodies return 204 No Content.
- PUT membership and KB linking operations are designed to be idempotent.
- Internal notes must never be visible to ticket requesters.
- Ticket reassignment must be atomic.
- GET operations must not modify business state.
- Proposed default page size is 20 and maximum page size is 100.
- Proposed attachment limit is 5 MiB per file.
- Proposed screenshot formats are PNG and JPEG.
- The three-day reopening window is interpreted as 72 elapsed hours.
- Illustrative access token expiry is 3600 seconds.

These proposed settings may be refined during implementation.

## 10. Validation Results

| Validation | Result |
|---|---|
| School library API operations: 25/25 | PASS |
| Bad endpoint corrections: 10/10 | PASS |
| JFS-27 API operations: 49/49 | PASS |
| HTTP method distribution | PASS |
| No duplicate method and path combinations | PASS |
| API versioning | PASS |
| URL naming syntax | PASS |
| Success status code consistency | PASS |
| Original sample endpoints: 4/4 | PASS |
| Request-response examples: 15/15 | PASS |
| Error response examples: 5/5 | PASS |

Consolidated JFS-27 static validation: 8/8 checks passed.

File: [API Design Validation Report](project/API-DESIGN-VALIDATION.md)

## 11. Folder Structure

    day-27-rest-design-principles/
    |-- README.md
    |-- daily-hands-on/
    |   |-- bad-endpoint-review.md
    |   |-- school-library-api-design.md
    |-- project/
    |   |-- API-DESIGN-VALIDATION.md
    |   |-- API-REQUEST-RESPONSE.md
    |   |-- JFS27-API-DESIGN.md
    |-- evidence/
        |-- 01-school-library-api-design-validation.png
        |-- 02-jfs27-api-design-validation.png

## 12. Technical Evidence

### School Library and Bad Endpoint Validation

![School Library API Validation](evidence/01-school-library-api-design-validation.png)

### JFS-27 REST API Validation

![JFS-27 API Design Validation](evidence/02-jfs27-api-design-validation.png)

## 13. Implementation Status and Limitations

Day 27 is a design and documentation activity.

No Java source code or database schema was modified.

The existing Day 26 Spring Boot application remains unchanged.

The 49 proposed business API operations have not been implemented or runtime-tested.

Static validation verifies documented structure and selected conventions, not complete semantic REST compliance or application behaviour.

Security enforcement, database integration, attachment storage, ticket merging, business-hour SLA calculation, detailed child-resource retrieval contracts and performance benchmarking require further implementation.

## 14. Learning Outcomes

- Learned to design resource-oriented REST APIs.
- Understood appropriate HTTP method selection.
- Learned the difference between safe and idempotent operations.
- Understood HTTP status code semantics.
- Designed versioned and role-aware API contracts.
- Connected REST design with existing database entities and transactions.
- Learned to document consistent JSON requests and responses.
- Understood API design validation before implementation.

## 15. Conclusion

Successfully completed Day 27 REST Design Principles with 25 school library API operations, 10 bad endpoint corrections, 49 project API operations and 15 representative request-response examples.

All eight consolidated project static validation checks passed.

The completed documentation establishes the foundation for subsequent Spring Boot REST controller development, validation, persistence and security.

Git commit message: day-27: rest-design-principles

Final status: DESIGN AND DOCUMENTATION COMPLETED.