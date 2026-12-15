# Day 28 — RESTful API Development — Part 1

## 1. Training Overview

- Week: 5
- Sprint: 3
- Module: 6
- Topic: RESTful API Development — Part 1
- Project: JFS-27 IT Helpdesk & Service Desk Ticketing

## 2. Learning Objectives

- Understand REST controllers and request mapping.
- Implement RESTful CRUD endpoints.
- Use path variables and query parameters.
- Implement request and response DTOs using Java records.
- Separate controllers, business logic and domain entities.
- Return appropriate HTTP status codes using ResponseEntity.
- Return Location headers for newly created resources.
- Test REST APIs using Postman.
- Implement REST controllers for the existing JFS-27 domain module.

## 3. Technologies Used

| Technology | Version / Purpose |
|---|---|
| Java | 21 |
| Spring Boot | 4.2.0 |
| Maven | 3.10.0 |
| Spring Web MVC | REST API development |
| Spring Boot Actuator | Application monitoring |
| Postman | API testing |
| JUnit | Regression testing |
| Git and GitHub | Version control |
| In-memory storage | Temporary resource persistence |

## 4. Key Concepts Learned

| Concept | Purpose |
|---|---|
| @RestController | Exposes REST endpoints returning response data |
| @RequestMapping | Defines the base URL |
| @GetMapping | Retrieves resources |
| @PostMapping | Creates resources |
| @PutMapping | Replaces resource details |
| @PatchMapping | Partially updates resources |
| @DeleteMapping | Deletes resources |
| @PathVariable | Extracts values from URL paths |
| @RequestParam | Extracts query parameters |
| @RequestBody | Converts incoming JSON into Java objects |
| ResponseEntity | Controls HTTP status, headers and response body |
| DTO Records | Define request and response data contracts |
| Mapping Layer | Converts domain entities into response DTOs |

## 5. Daily Hands-on — Books REST API

Developed a Spring Boot REST API for managing books using in-memory storage.

### Application Architecture

Client → REST Controller → Service → In-memory Storage

The application uses separate entity, DTO, mapper, service and controller components.

### Implemented Features

- Retrieve all books.
- Retrieve a book by ID.
- Search books by title.
- Create a new book.
- Update an existing book.
- Partially update book details.
- Delete a book.
- Handle nonexistent resources.
- Validate incoming book details.
- Return structured error responses.

### API Endpoints

Base URL: `http://localhost:8080/api/v1/books`

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| GET | /api/v1/books | Retrieve all books | 200 |
| GET | /api/v1/books/{id} | Retrieve a specific book | 200 |
| GET | /api/v1/books?title=java | Search by title | 200 |
| POST | /api/v1/books | Create a book | 201 |
| PUT | /api/v1/books/{id} | Update a book | 200 |
| PATCH | /api/v1/books/{id} | Partially update a book | 200 |
| DELETE | /api/v1/books/{id} | Delete a book | 204 |

### Sample Create Request

```json
{
    "title": "Clean Code",
    "author": "Robert C. Martin",
    "price": 799.0
}
```

Successful creation returns HTTP 201 Created with a Location header identifying the newly created book.

Successful deletion returns HTTP 204 No Content with an empty response body.

### Error Handling

- Invalid input returns 400 Bad Request.
- Nonexistent resources return 404 Not Found.
- Internal exception details and stack traces are excluded from error responses.

## 6. Project Integration — JFS-27 IT Helpdesk

Implemented a versioned REST API for the existing ticket-service module.

The implementation reuses the existing TicketService business logic and in-memory storage instead of introducing a separate ticket repository.

### New Java Components

| Component | Responsibility |
|---|---|
| TicketCreateRequest.java | Ticket creation request DTO |
| TicketUpdateRequest.java | Partial ticket update DTO |
| TicketResponse.java | Public ticket response DTO |
| TicketApiService.java | Validation, business logic integration and DTO mapping |
| TicketRestController.java | REST endpoint definitions |

### Project Architecture

Client → TicketRestController → TicketApiService → Existing TicketService → In-memory Storage

### Implemented Project Endpoints

Base URL: `http://localhost:8081/api/v1/tickets`

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| GET | /api/v1/tickets | Retrieve all tickets | 200 |
| GET | /api/v1/tickets/{id} | Retrieve a ticket | 200 |
| GET | /api/v1/tickets?status=OPEN | Filter by status | 200 |
| GET | /api/v1/tickets?priority=HIGH | Filter by priority | 200 |
| POST | /api/v1/tickets | Create a ticket | 201 |
| PATCH | /api/v1/tickets/{id} | Partially update a ticket | 200 |

### Existing Endpoint Compatibility

The existing Day 26 endpoint remains operational:

`GET /api/tickets/summary`

It reflects tickets created and updated through the new REST API, demonstrating shared service state.

## 7. Business Rules Implemented

- Ticket IDs are generated dynamically.
- Newly created tickets have OPEN status.
- Required ticket fields cannot be empty.
- Supported priorities are LOW, MEDIUM, HIGH and CRITICAL.
- Supported statuses are OPEN, IN_PROGRESS, RESOLVED and CLOSED.
- Closing a ticket records its closure timestamp.
- Closed tickets must be reopened before transitioning to other active statuses.
- Reopening is restricted to the existing three-day reopening window.
- Successful reopening clears the closure timestamp.
- Partial updates preserve unspecified fields.
- Internal notes are excluded from public response DTOs.

## 8. HTTP Status Codes Verified

| Status Code | Meaning | Scenario |
|---|---|---|
| 200 | OK | Successful retrieval or update |
| 201 | Created | Successful resource creation |
| 204 | No Content | Successful book deletion |
| 400 | Bad Request | Invalid request data |
| 404 | Not Found | Nonexistent resource |
| 409 | Conflict | Prohibited ticket status transition |

## 9. Postman Testing

Two Postman collections were created, executed and exported in Collection v2.1 format.

### Books REST API Collection

- Requests: 9
- Passed assertions: 19
- Failed assertions: 0
- Average response time: 103 ms

### JFS-27 Ticket REST API Collection

- Requests: 15
- Passed assertions: 47
- Failed assertions: 0
- Average response time: 41 ms
- Collection execution duration: 3.559 seconds

### Collection Variables

- bookId
- networkTicketId
- softwareTicketId

These variables are populated dynamically from successful resource creation responses.

The exported JSON files were verified for valid JSON, request counts, collection schema version, test script presence and collection variables.

## 10. Regression Testing

| Testing Category | Passed | Failed |
|---|---:|---:|
| Books API Postman assertions | 19 | 0 |
| JFS-27 API Postman assertions | 47 | 0 |
| Day 15 Java feature checks | 18 | 0 |
| Day 16 Java feature checks | 7 | 0 |
| Day 17 Java feature checks | 16 | 0 |
| Development profile JUnit tests | 8 | 0 |
| Production profile JUnit tests | 5 | 0 |
| Total | 120 | 0 |

All 120 recorded checks passed.

The expired reopening window was verified through the existing Java service-level regression test. Successful reopening was also verified through the REST API.

## 11. Maven Build Verification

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

- Build status: BUILD SUCCESS
- Total build duration: 50.948 seconds
- JUnit tests: 13 passed
- Failures: 0
- Errors: 0
- Skipped: 0

## 12. How to Run

### Books REST API

Navigate to the daily hands-on application:

```powershell
cd daily-hands-on/BooksAPI
mvn spring-boot:run
```

Access:

`http://localhost:8080/api/v1/books`

### JFS-27 Ticket REST API

Navigate to the project's ticket-service module:

```powershell
cd C:\dev\hcl-training\2.project\JFS-27-IT-Helpdesk\ticket-service
mvn spring-boot:run
```

Access:

`http://localhost:8081/api/v1/tickets`

### Running Postman Tests

1. Import the corresponding exported Postman collection.
2. Start the appropriate Spring Boot application.
3. Open the collection runner.
4. Select all requests in their numbered order.
5. Run one iteration.
6. Verify the test results.

## 13. Deliverables

- Books REST API source code.
- JFS-27 ticket REST API implementation.
- Books API Postman collection.
- JFS-27 Ticket API Postman collection.
- Project integration documentation.
- Technical evidence screenshots.
- README documentation.

### Exported Collections

- `postman/day-28-books-api.postman_collection.json`
- `postman/day-28-jfs27-ticket-api.postman_collection.json`

## 14. Current Limitations

- Both applications use in-memory storage.
- Data is lost when the applications restart.
- MySQL persistence is not integrated into these REST endpoints.
- Authentication and role-based authorization are not implemented for the new endpoints.
- The createdBy field represents a demonstration requester identity.
- Automatic assignment and SLA initialization are not connected to the new ticket creation endpoint.
- Pagination and large-scale performance testing remain pending.
- The expired reopening window has not been tested directly through an HTTP request.
- Public response DTOs exclude internal notes, but full role-based access control remains pending.
- Permanent ticket deletion is intentionally not exposed.

## 15. Conclusion

Successfully implemented RESTful API development concepts through a standalone Books API and integration with the JFS-27 IT Helpdesk ticket-service module.

The implementation demonstrates REST controllers, request mapping, DTO records, entity-to-DTO mapping, HTTP status codes, Location headers, input validation and automated API testing.

Both Postman collections passed all configured assertions. Existing Java features and Spring Boot profile tests also passed regression testing, and all five Maven reactor components built successfully.