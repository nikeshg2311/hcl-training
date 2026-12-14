# JFS-27 IT Helpdesk – REST API Design Specification

## 1. Project Overview

- Project ID: JFS-27
- Project Title: IT Helpdesk & Service Desk Ticketing
- Domain: IT Operations
- Level: Moderate
- Training Day: 27
- Topic: REST Design Principles

Employees raise IT tickets, which are prioritized, assigned to support groups, tracked under SLA and resolved using a knowledge base.

## 2. Source Requirements

The API design is based on the original JFS-27 project catalog and the Day 27 training rubric.

### Original Sample REST Endpoints

| Method | Endpoint |
|---|---|
| POST | /api/v1/tickets |
| PATCH | /api/v1/tickets/{id} |
| POST | /api/v1/tickets/{id}/comments |
| GET | /api/v1/kb?q= |

All four sample endpoints are retained in the proposed API specification.

### Functional Requirements

| ID | Requirement |
|---|---|
| FR1 | Employee can create ticket and attach screenshot |
| FR2 | System auto-assigns to agent in group |
| FR3 | Agent can change status, priority and add notes |
| FR4 | System tracks SLA and flags breaches |
| FR5 | Lead can reassign tickets |
| FR6 | Agent can link KB article to ticket |
| FR7 | Employee can reopen within 3 days |
| FR8 | Lead can view agent metrics |

### Non-Functional Requirements

| ID | Requirement |
|---|---|
| NFR-P1 | Internal notes never visible to requester |
| NFR-P2 | Ticket list with 100k rows paginated in less than 500 ms |
| NFR-P3 | SLA calculation excludes non-working hours |
| NFR-P4 | Attachments size/type limits |

Additional catalog features include ticket merging, CSAT surveys, knowledge base management and agent performance dashboards.

## 3. API Design Conventions

- Base path: /api/v1
- Request and response format: JSON unless otherwise specified.
- Attachment uploads use multipart/form-data.
- Resource collections use plural nouns.
- Multi-word resources use lowercase kebab-case.
- Resource identifiers appear in path parameters.
- Filtering, searching, sorting and pagination use query parameters.
- Protected requests carry authentication credentials independently.
- Resource creation returns 201 Created with a Location header.
- Successful deletion returns 204 No Content without a response body.
- Empty collections return 200 OK.
- GET requests do not modify business resource state.
- Passwords, password hashes and access tokens must not appear in ordinary user resource responses.

The original /kb search endpoint is retained as a catalog search alias for compatibility.

## 4. Service Ownership

| Service | Responsibility |
|---|---|
| auth-service | Authentication and user management |
| ticket-service | Tickets, comments, attachments, assignments, SLA, support groups, categories and CSAT |
| kb-service | Knowledge base articles and search |
| report-service | Ticket, agent, SLA and CSAT reports |

The original catalog associates Reports with kb-service. This design retains the existing separate report-service Maven module.

The ticket-service owns ticket-article relationships and validates referenced articles through the knowledge base service.

## 5. Role Abbreviations

- E: Employee
- A: Agent
- L: Team Lead
- AD: Admin
- ALL: All authenticated roles, subject to resource-level authorization
- PUBLIC: Authentication is not required before making the request

Role permissions in this document are proposed design policies.

All protected operations require valid authentication. Role permissions do not automatically grant access to every resource.

## 6. Auth and User API – auth-service

| Resource | Method | URL | Access | Request | Response | Success | Errors |
|---|---|---|---|---|---|---|---|
| Tokens | POST | /api/v1/auth/tokens | PUBLIC | Email, password | Access token, expiry, role | 200 | 400, 401, 422, 500 |
| Users | GET | /api/v1/users | AD | Role, active, page, size | Paginated users | 200 | 400, 401, 403, 500 |
| Users | POST | /api/v1/users | AD | Name, email, password, role | Created user | 201 | 400, 401, 403, 409, 422, 500 |
| Users | GET | /api/v1/users/{userId} | ALL | User ID | Authorized user details | 200 | 401, 403, 404, 500 |
| Users | PATCH | /api/v1/users/{userId} | AD | Name, email, role or active | Updated user | 200 | 400, 401, 403, 404, 409, 422, 500 |

### Business Rules

- Passwords must be securely hashed.
- Email addresses must be unique.
- Non-admin users may retrieve only their own user record through the user details endpoint.
- Inactive users must not receive new access tokens.
- User deactivation is preferred over permanent deletion to preserve ticket history.
- The token endpoint issues an access credential and returns 200 OK with Cache-Control: no-store. Secret access tokens must never appear in URLs.
- Token expiry and revocation policies require implementation during the security module.

## 7. Ticket API – ticket-service

| Resource | Method | URL | Access | Request | Response | Success | Errors |
|---|---|---|---|---|---|---|---|
| Tickets | POST | /api/v1/tickets | E | Title, description, categoryId, priority | Created ticket | 201 | 400, 401, 403, 404, 409, 422, 500 |
| Tickets | GET | /api/v1/tickets | ALL | Status, priority, categoryId, groupId, page, size, sort | Authorized paginated tickets | 200 | 400, 401, 500 |
| Tickets | GET | /api/v1/tickets/{id} | ALL | Ticket ID | Authorized ticket details | 200 | 401, 403, 404, 500 |
| Tickets | PATCH | /api/v1/tickets/{id} | ALL | Permitted status, priority or description fields | Updated ticket | 200 | 400, 401, 403, 404, 409, 422, 500 |
| Ticket merges | POST | /api/v1/tickets/{id}/merges | L, AD | Source ticket ID, reason | Created merge record | 201 | 400, 401, 403, 404, 409, 422, 500 |

### Business Rules

- The requester identity is derived from authentication.
- New tickets receive an OPEN status.
- Ticket creation triggers automatic assignment and SLA initialization.
- Employees cannot assign tickets or change priority through PATCH.
- Employees may update permitted descriptions of their own OPEN tickets and reopen eligible CLOSED tickets.
- Agents may update tickets assigned to them.
- Team leads may update tickets within their managed support groups.
- Admin access remains subject to audit and data protection rules.
- Ticket reopening is permitted only within three days of closure.
- Ticket merging preserves source ticket history and prevents circular merges.
- Tickets are not permanently deleted through this API.

## 8. Comments and Attachments API - ticket-service

| Resource | Method | URL | Access | Request | Response | Success | Errors |
|---|---|---|---|---|---|---|---|
| Comments | GET | /api/v1/tickets/{id}/comments | ALL | Ticket ID, page, size | Authorized comments | 200 | 400, 401, 403, 404, 500 |
| Comments | POST | /api/v1/tickets/{id}/comments | ALL | Content, isInternal | Created comment | 201 | 400, 401, 403, 404, 422, 500 |
| Attachments | GET | /api/v1/tickets/{id}/attachments | ALL | Ticket ID | Authorized attachment metadata | 200 | 401, 403, 404, 500 |
| Attachments | POST | /api/v1/tickets/{id}/attachments | ALL | Multipart file | Created attachment metadata | 201 | 400, 401, 403, 404, 413, 415, 422, 500 |
| Attachments | GET | /api/v1/tickets/{id}/attachments/{attachmentId} | ALL | Ticket ID, attachment ID | File content | 200 | 401, 403, 404, 500 |
| Attachments | DELETE | /api/v1/tickets/{id}/attachments/{attachmentId} | AD | Ticket ID, attachment ID | No response body | 204 | 401, 403, 404, 409, 500 |

### Business Rules

- Employees can create only public comments.
- Internal notes are restricted to authorized support personnel.
- Internal notes must never be visible to the ticket requester.
- Requester restrictions take precedence even if the requester has another support role.
- Internal notes must not be exposed through ticket details, exports or search responses.
- Attachments are validated by size, content type and actual file content.
- Proposed initial attachment limit: 5 MiB per file.
- Proposed supported screenshot formats: PNG and JPEG.
- Attachment removal must respect audit and retention requirements.
- Oversized uploads return 413 Content Too Large.
- Unsupported media types return 415 Unsupported Media Type.

The exact attachment size and format limits are proposed design decisions because the original catalog does not specify numerical limits.
## 9. Categories and Support Groups API - ticket-service

| Resource | Method | URL | Access | Request | Response | Success | Errors |
|---|---|---|---|---|---|---|---|
| Categories | GET | /api/v1/categories | ALL | None | Category collection | 200 | 401, 500 |
| Categories | POST | /api/v1/categories | AD | Name, description | Created category | 201 | 400, 401, 403, 409, 422, 500 |
| Categories | PATCH | /api/v1/categories/{categoryId} | AD | Name, description | Updated category | 200 | 400, 401, 403, 404, 409, 422, 500 |
| Support groups | GET | /api/v1/support-groups | A, L, AD | Pagination | Authorized group collection | 200 | 400, 401, 403, 500 |
| Support groups | POST | /api/v1/support-groups | AD | Name, description | Created support group | 201 | 400, 401, 403, 409, 422, 500 |
| Support groups | PATCH | /api/v1/support-groups/{groupId} | AD | Name, description | Updated support group | 200 | 400, 401, 403, 404, 409, 422, 500 |
| Group members | GET | /api/v1/support-groups/{groupId}/members | A, L, AD | Group ID | Authorized member collection | 200 | 401, 403, 404, 500 |
| Group members | PUT | /api/v1/support-groups/{groupId}/members/{userId} | AD | Group ID, user ID | Created membership or no body | 201, 204 | 401, 403, 404, 409, 422, 500 |
| Group members | DELETE | /api/v1/support-groups/{groupId}/members/{userId} | AD | Group ID, user ID | No response body | 204 | 401, 403, 404, 409, 500 |

### Business Rules

- Categories and support group names must be unique.
- Support group membership is validated before assigning tickets.
- PUT creates a membership at a known resource URL if it does not exist and returns 201.
- Repeating the same membership PUT returns 204 without creating duplicate memberships.
- Removing an agent with active assignments may return 409 until those assignments are reassigned.

## 10. Assignment and SLA API - ticket-service

| Resource | Method | URL | Access | Request | Response | Success | Errors |
|---|---|---|---|---|---|---|---|
| Assignments | GET | /api/v1/tickets/{id}/assignments | A, L, AD | Ticket ID | Assignment history | 200 | 401, 403, 404, 500 |
| Assignments | POST | /api/v1/tickets/{id}/assignments | L, AD | Agent ID, reassignment reason | Created assignment | 201 | 400, 401, 403, 404, 409, 422, 500 |
| SLA policies | GET | /api/v1/sla-policies | A, L, AD | Pagination | SLA policy collection | 200 | 400, 401, 403, 500 |
| SLA policies | POST | /api/v1/sla-policies | AD | Name, responseMinutes, resolutionMinutes | Created policy | 201 | 400, 401, 403, 409, 422, 500 |
| SLA policies | PATCH | /api/v1/sla-policies/{policyId} | AD | Selected policy fields | Updated policy | 200 | 400, 401, 403, 404, 409, 422, 500 |
| SLA events | GET | /api/v1/tickets/{id}/sla-events | A, L, AD | Ticket ID | SLA event collection | 200 | 401, 403, 404, 500 |
| SLA breaches | GET | /api/v1/sla-events | L, AD | Breached, eventType, groupId, page, size | Authorized SLA event collection | 200 | 400, 401, 403, 500 |

### Business Rules

- Automatic assignment occurs internally during ticket creation.
- Round-robin assignment is performed within the relevant support group.
- If no eligible agent is available, the ticket remains OPEN and unassigned for later assignment.
- Reassignment closes the previous active assignment and creates a new assignment atomically.
- A ticket must not have multiple active assignments.
- SLA deadlines are calculated using configured business hours, holidays and time zone.
- Non-working hours must be excluded from SLA calculations.
- Response and resolution SLA events are tracked separately.
- Breach detection is performed by server-side processing, not by modifying state during GET requests.
## 11. Knowledge Base API - kb-service

| Resource | Method | URL | Access | Request | Response | Success | Errors |
|---|---|---|---|---|---|---|---|
| KB search | GET | /api/v1/kb?q={query} | ALL | Search query, page, size | Matching authorized articles | 200 | 400, 401, 500 |
| KB articles | GET | /api/v1/kb-articles | ALL | Status, page, size | Authorized article collection | 200 | 400, 401, 500 |
| KB articles | GET | /api/v1/kb-articles/{articleId} | ALL | Article ID | Article details | 200 | 401, 403, 404, 500 |
| KB articles | POST | /api/v1/kb-articles | A, L, AD | Title, content | Created draft article | 201 | 400, 401, 403, 422, 500 |
| KB articles | PUT | /api/v1/kb-articles/{articleId} | A, L, AD | Complete editable article content | Updated article | 200 | 400, 401, 403, 404, 409, 422, 500 |
| KB articles | PATCH | /api/v1/kb-articles/{articleId} | A, L, AD | Permitted title, content or status fields | Updated article | 200 | 400, 401, 403, 404, 409, 422, 500 |

### Business Rules

- The original GET /api/v1/kb?q= endpoint is retained.
- Employees can access published articles only.
- Agents can create and edit their own draft articles.
- Team leads and administrators can publish or archive authorized articles.
- Article history is retained rather than permanently deleting published articles.
- PUT replaces the complete editable article content.
- PUT returns 404 if the article does not exist.
- Server-managed identifiers and timestamps cannot be overwritten by clients.

## 12. Ticket Knowledge Base Links API - ticket-service

| Resource | Method | URL | Access | Request | Response | Success | Errors |
|---|---|---|---|---|---|---|---|
| Ticket article links | GET | /api/v1/tickets/{id}/kb-articles | ALL | Ticket ID | Authorized linked articles | 200 | 401, 403, 404, 500 |
| Ticket article links | PUT | /api/v1/tickets/{id}/kb-articles/{articleId} | A, L, AD | Ticket ID, article ID | Created link or no body | 201, 204 | 401, 403, 404, 409, 422, 500 |
| Ticket article links | DELETE | /api/v1/tickets/{id}/kb-articles/{articleId} | A, L, AD | Ticket ID, article ID | No response body | 204 | 401, 403, 404, 500 |

### Business Rules

- The ticket and knowledge base article must exist.
- Only eligible published articles may be linked.
- The ticket-article combination must be unique.
- Repeating the same PUT request must not create duplicate links.
- Removing a link does not delete the article.
- Knowledge base service integration is planned for a subsequent implementation phase.

## 13. CSAT Survey API - ticket-service

| Resource | Method | URL | Access | Request | Response | Success | Errors |
|---|---|---|---|---|---|---|---|
| CSAT responses | POST | /api/v1/tickets/{id}/csat-responses | E | Rating, feedback | Created CSAT response | 201 | 400, 401, 403, 404, 409, 422, 500 |
| CSAT responses | GET | /api/v1/tickets/{id}/csat-responses | ALL | Ticket ID | Authorized feedback collection | 200 | 401, 403, 404, 500 |

### Business Rules

- Only the ticket requester can submit feedback.
- Feedback is accepted for eligible closed tickets.
- Rating must be an integer between 1 and 5.
- Only one CSAT response is permitted per ticket.
- Duplicate submissions return 409 Conflict.
- Feedback access must respect ticket ownership and support group authorization.

## 14. Reports API - report-service

| Resource | Method | URL | Access | Request | Response | Success | Errors |
|---|---|---|---|---|---|---|---|
| Agent performance | GET | /api/v1/reports/agent-performance | L, AD | Group ID, date range, page, size | Agent metrics collection | 200 | 400, 401, 403, 500 |
| Agent performance | GET | /api/v1/reports/agent-performance/{agentId} | L, AD | Agent ID, date range | Individual agent metrics | 200 | 400, 401, 403, 404, 500 |
| Ticket summary | GET | /api/v1/reports/ticket-summary | L, AD | Group ID, date range | Ticket status and priority totals | 200 | 400, 401, 403, 500 |
| SLA compliance | GET | /api/v1/reports/sla-compliance | L, AD | Group ID, date range | SLA compliance metrics | 200 | 400, 401, 403, 500 |
| CSAT summary | GET | /api/v1/reports/csat-summary | L, AD | Group ID, date range | Average rating and response count | 200 | 400, 401, 403, 500 |
| Group workload | GET | /api/v1/reports/group-workload | L, AD | Group ID, page, size | Support group workload metrics | 200 | 400, 401, 403, 500 |

### Business Rules

- Team leads can view metrics only for their managed groups.
- Admins can view organization-wide metrics.
- Agent performance includes resolved ticket count, SLA breaches and mean time to resolution.
- MTTR calculation must define eligible completed tickets and the measurement period.
- SLA compliance excludes incomplete events from completed-event compliance calculations.
- Pending overdue events are reported separately.
- Empty datasets return zero counts and null averages where no average can be calculated.
## 15. HTTP Status Code Standards

| Code | Meaning | Usage |
|---|---|---|
| 200 | OK | Successful retrieval or update with response |
| 201 | Created | New resource created |
| 204 | No Content | Successful operation without response body |
| 400 | Bad Request | Malformed JSON or invalid query parameters |
| 401 | Unauthorized | Missing or invalid authentication |
| 403 | Forbidden | Insufficient permission |
| 404 | Not Found | Resource does not exist |
| 409 | Conflict | Duplicate resource or conflicting state |
| 413 | Content Too Large | Attachment exceeds configured limit |
| 415 | Unsupported Media Type | Unsupported request media type |
| 422 | Unprocessable Content | Valid request syntax with invalid field values |
| 500 | Internal Server Error | Unexpected server failure |

A 401 response for a protected bearer-token endpoint includes an appropriate WWW-Authenticate challenge.

A 204 response must not contain a response body.

## 16. Pagination and Performance

Example:

    GET /api/v1/tickets?status=OPEN&priority=HIGH&page=0&size=20&sort=createdAt,desc

Proposed pagination policy:

- Default page size: 20.
- Maximum page size: 100.
- Page numbering starts at zero.
- Only supported filtering and sorting fields are accepted.
- Ticket ID is used as a deterministic sorting tie-breaker.
- Invalid pagination values return 400 Bad Request.
- Authorization filtering occurs before pagination.
- Database indexes support common ticket filters and ordering.
- Responses use lightweight ticket summary representations.

Performance acceptance target:

Ticket listing with 100,000 records must complete in less than 500 milliseconds under agreed benchmark conditions.

This performance target has not been benchmarked during Day 27.

## 17. Functional Requirement Traceability

| Requirement | Supporting API | Design Coverage |
|---|---|---|
| FR1 | POST /api/v1/tickets and POST /api/v1/tickets/{id}/attachments | Ticket creation and screenshot upload |
| FR2 | POST /api/v1/tickets | Internal automatic assignment |
| FR3 | PATCH /api/v1/tickets/{id} and POST /api/v1/tickets/{id}/comments | Status, priority and notes |
| FR4 | GET /api/v1/tickets/{id}/sla-events and GET /api/v1/sla-events | SLA monitoring and breach reporting |
| FR5 | POST /api/v1/tickets/{id}/assignments | Lead reassignment |
| FR6 | PUT /api/v1/tickets/{id}/kb-articles/{articleId} | Knowledge base linking |
| FR7 | PATCH /api/v1/tickets/{id} | Reopening within three days |
| FR8 | GET /api/v1/reports/agent-performance | Agent performance metrics |

## 18. Non-Functional Requirement Traceability

| Requirement | Proposed Design Control | Verification Status |
|---|---|---|
| NFR-P1 | Server-side filtering of internal notes | Design only |
| NFR-P2 | Pagination, projections and indexed queries | Benchmark pending |
| NFR-P3 | Business-calendar-aware SLA calculation | Implementation pending |
| NFR-P4 | File size and content type validation | Implementation pending |

## 19. Existing Database Alignment

The API design builds upon the existing project database entities:

- app_user
- category
- support_group
- support_group_member
- sla_policy
- ticket
- assignment
- comment
- sla_event
- kb_article
- ticket_kb_article
- csat

Future schema extensions are required for attachment metadata, ticket merge records and business calendars.

Authentication token persistence or revocation storage may also be required depending on the selected security architecture.

No database schema changes are performed during Day 27.

## 20. API Operation Summary

| API Group | Operations |
|---|---|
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

| Method | Count |
|---|---|
| GET | 25 |
| POST | 12 |
| PUT | 3 |
| PATCH | 6 |
| DELETE | 3 |
| Total | 49 |

## 21. Implementation Status

This document specifies 49 proposed REST API operations covering four service modules, eight functional requirements and four project-specific non-functional requirements.

All four original sample endpoints are retained.

The existing Day 26 Spring Boot ticket-service remains unchanged. Its welcome, configuration, summary and Actuator endpoints are separate from the proposed versioned business API.

The proposed endpoints have not been implemented or runtime-tested.

Security enforcement, database integration, business-hour SLA calculation, attachment storage, ticket merging, service-to-service communication and performance benchmarking remain future implementation tasks.

## 22. Conclusion

The JFS-27 REST API specification provides a resource-oriented, versioned and role-aware design for the IT Helpdesk project.

The design establishes a foundation for subsequent Spring Boot REST controller development, validation, persistence, security and microservice integration.