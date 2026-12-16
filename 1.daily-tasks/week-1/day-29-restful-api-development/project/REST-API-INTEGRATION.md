# JFS-27 IT Helpdesk - Day 29 REST API Integration

## 1. Objective

Extend the existing Ticket REST API with JSON/XML content
negotiation, partial resource updates and nested public
comment endpoints.

Preserve the existing ticket management business logic
and maintain compatibility with earlier project features.

## 2. Modified and Added Files

### Modified Files

- ticket-service/pom.xml
- TicketRestController.java
- TicketApiService.java

### Newly Added Files

- CommentCreateRequest.java
- CommentResponse.java

## 3. XML Dependency

The following dependency was added to the ticket-service
Maven configuration:

    <dependency>
        <groupId>tools.jackson.dataformat</groupId>
        <artifactId>jackson-dataformat-xml</artifactId>
    </dependency>

The dependency version is managed by the Spring Boot BOM.

This enables XML serialization and deserialization.

## 4. Architecture

    Client / Postman
           |
           v
    TicketRestController
           |
           v
    TicketApiService
           |
           +-- Existing TicketService
           |       |
           |       +-- In-memory ticket storage
           |
           +-- In-memory public comment storage

The controller handles HTTP requests and responses.

The API service handles validation, business operations
and DTO mapping.

The existing TicketService continues to manage core
ticket functionality.

## 5. Content Negotiation

The controller supports:

- application/json
- application/xml

The consumes attribute controls supported request formats.

The produces attribute controls supported response formats.

Unsupported media representations are handled using
HTTP 406 and HTTP 415.

## 6. Ticket Endpoints

| Method | Endpoint | Success Status |
|--------|----------|----------------|
| POST | /api/v1/tickets | 201 |
| GET | /api/v1/tickets | 200 |
| GET | /api/v1/tickets/{id} | 200 |
| PATCH | /api/v1/tickets/{id} | 200 |

### Ticket Creation

POST /api/v1/tickets

Content-Type: application/json

    {
        "title": "Unable to connect to WiFi",
        "description": "Office WiFi is not connecting",
        "category": "NETWORK",
        "priority": "HIGH",
        "createdBy": "employee1"
    }

The ticket is assigned a generated ID and OPEN status.

The response contains HTTP 201 and a Location header.

### Ticket Filtering

GET /api/v1/tickets?status=IN_PROGRESS&priority=CRITICAL

The API supports optional status and priority filters.

## 7. Partial Ticket Updates

PATCH /api/v1/tickets/{id}

Example JSON request:

    {
        "priority": "CRITICAL"
    }

Example XML request:

    <TicketUpdateRequest>
        <status>IN_PROGRESS</status>
    </TicketUpdateRequest>

Only supplied fields are modified.

Unspecified fields retain their previous values.

Invalid updates are rejected before modifying the ticket.

Existing ticket closure and reopening rules are preserved.

## 8. Nested Public Comment Resources

A ticket can contain multiple public comments.

    Ticket
      |
      +-- Comment 1
      +-- Comment 2
      +-- Comment N

### Add Public Comment

POST /api/v1/tickets/{id}/comments

Success status: 201 Created

Example JSON request:

    {
        "author": "employee1",
        "content": "I am still facing the WiFi connectivity issue."
    }

Example XML request:

    <CommentCreateRequest>
        <author>agent1</author>
        <content>Our support team is investigating the network issue.</content>
    </CommentCreateRequest>

### Retrieve Public Comments

GET /api/v1/tickets/{id}/comments

Success status: 200 OK

The endpoint returns comments associated with the
specified parent ticket.

An existing ticket without comments returns an empty
JSON array when JSON is requested.

A nonexistent ticket returns HTTP 404.

## 9. Comment DTOs

### CommentCreateRequest

Fields:

- author: String
- content: String

### CommentResponse

Fields:

- commentId: Long
- ticketId: Long
- author: String
- content: String
- createdAt: LocalDateTime

Java records provide concise and immutable DTOs.

## 10. Comment Storage

Public comments are stored using:

    Map<Long, List<CommentResponse>>

The ticket ID acts as the map key.

Each ticket has its own list of comments.

Comment IDs are generated automatically using an
incrementing counter.

computeIfAbsent creates a comment list when required.

List.copyOf prevents callers from modifying the
original comment list.

The API service synchronizes its public operations.
This does not establish application-wide thread safety.

## 11. Validation and Error Handling

| Scenario | HTTP Status |
|----------|-------------|
| Successful ticket or comment creation | 201 |
| Successful retrieval | 200 |
| Successful partial update | 200 |
| Empty comment author | 400 |
| Empty comment content | 400 |
| Invalid ticket status | 400 |
| Nonexistent parent ticket | 404 |
| Unsupported Accept header | 406 |
| Unsupported Content-Type | 415 |
| Invalid closed-ticket transition | 409 |

Failed validation does not create a comment or apply
the invalid ticket update.

## 12. Security Considerations

Public comments are stored separately from existing
internal ticket notes.

TicketResponse does not expose the internal notes field.

However, this is a structural separation rather than
complete role-based access control.

The current implementation does not authenticate users,
verify comment author identity or enforce ticket ownership.

The public comment endpoint does not explicitly reject
unsupported internal-comment flags.

Production implementation requires authentication,
authorization and explicit internal-note visibility rules.

## 13. API Versioning

All new REST endpoints use the /api/v1 prefix.

URI-based versioning provides an explicit API version
within the resource path.

Only version 1 is implemented.

Existing legacy endpoints remain available.

## 14. Automated API Testing


Final collection execution:
- Total requests: 22
- Tests passed: 64/64
- Failed tests: 0
- Errors: 0

Postman collection:

Day 29 - JFS-27 Ticket REST API

Configured requests: 22

Configured automated tests: 64

The collection covers:

- JSON and XML ticket creation.
- JSON and XML ticket retrieval.
- Unsupported media formats.
- JSON and XML PATCH operations.
- Preservation of unchanged ticket fields.
- Combined status and priority filtering.
- Empty comment lists.
- JSON and XML comment creation.
- JSON and XML comment retrieval.
- Multiple comments under a ticket.
- Comment isolation.
- Nonexistent parent ticket validation.
- Empty author and content validation.
- Invalid ticket status validation.
- Preservation of state after invalid requests.

Initial collection execution passed all 59 executed tests.

The missing XML ticket creation test script was identified,
restored and verified in the exported collection.

## 15. Regression Testing

| Feature Test | Passed | Failed |
|--------------|--------|--------|
| Day 15 | 18 | 0 |
| Day 16 | 7 | 0 |
| Day 17 | 16 | 0 |
| Total | 41 | 0 |

The existing feature tests verified Optional handling,
assignment, SLA operations, ticket reopening, asynchronous
processing, enums, records and notifications.

### JUnit Results

| Suite | Passed | Failed | Errors |
|-------|--------|--------|--------|
| Development Profile | 8 | 0 | 0 |
| Production Profile | 5 | 0 | 0 |
| Total | 13 | 0 | 0 |

## 16. Build and Execution

Build the complete Maven project:

    mvn clean package

Start the ticket-service:

    mvn -pl ticket-service spring-boot:run

Service port: 8081

## 17. Current Scope and Limitations

- Six REST operations are implemented in the current
  ticket domain API.
- Ticket and comment storage is in memory.
- Database integration is pending.
- Comment-specific GET, PUT and DELETE operations
  are not implemented.
- Comment creation returns 201 with the response body
  but without an individual resource Location header.
- Authentication and authorization are pending.
- Production pagination and performance requirements
  have not been validated.
- The entire Day 27 API design is not yet implemented.

## 18. Conclusion

Day 29 extends the Ticket REST API with content
negotiation, partial updates and nested public comments.

The implementation maintains the existing ticket
business logic and establishes a foundation for future
database and security integration.