# Day 29 - RESTful API Development - Part 2

## 1. Training Overview

- Week: 5
- Sprint: 3
- Module: 6
- Topic: RESTful API Development - Part 2
- Project: JFS-27 IT Helpdesk and Service Desk Ticketing

## 2. Learning Objectives

- Understand HTTP content negotiation.
- Support JSON and XML request and response formats.
- Understand Accept and Content-Type headers.
- Use produces and consumes in Spring REST controllers.
- Implement PATCH for partial resource updates.
- Implement nested REST resources.
- Understand URI-based API versioning.
- Validate REST APIs using automated Postman tests.

## 3. Technologies Used

- Java 21
- Spring Boot 4.2.0
- Spring MVC
- Maven 3.10.0
- Jackson XML
- Postman
- Git and GitHub
- Visual Studio Code

## 4. Concepts Learned

### 4.1 Content Negotiation

Content negotiation allows clients to request resource
representations in supported formats.

Accept: application/json
Accept: application/xml

The server selects the appropriate response representation
based on the Accept header.

### 4.2 Content-Type

The Content-Type header identifies the format of the
request body.

Supported request formats:

- application/json
- application/xml

### 4.3 Produces and Consumes

The produces attribute defines supported response formats.

The consumes attribute defines supported request formats.

Unsupported response formats return HTTP 406.

Unsupported request formats return HTTP 415.

### 4.4 PATCH Partial Updates

PATCH modifies selected fields of an existing resource
without replacing its complete representation.

Unspecified fields retain their existing values.

Validation is performed before applying updates.

### 4.5 Nested Resources

Nested resources represent relationships between entities.

Examples:

- /api/v1/authors/{id}/books
- /api/v1/tickets/{id}/comments

The parent resource must exist before accessing its
associated child resources.

### 4.6 API Versioning

URI-based versioning is used through the /api/v1 prefix.

This provides a foundation for introducing future API
versions without immediately replacing existing routes.

Only version 1 is implemented in this exercise.

## 5. Daily Hands-on - Books REST API

The Books API developed on Day 28 was extended with:

- JSON and XML response representations.
- JSON and XML request body support.
- PATCH partial updates.
- Nested author-book resources.
- In-memory author identification.
- Unsupported media format handling.
- Request validation and error handling.

### Books API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/v1/books | Retrieve all books |
| GET | /api/v1/books?title=java | Search books |
| GET | /api/v1/books/{id} | Retrieve a book |
| POST | /api/v1/books | Create a book |
| PUT | /api/v1/books/{id} | Replace book details |
| PATCH | /api/v1/books/{id} | Partially update a book |
| DELETE | /api/v1/books/{id} | Delete a book |
| GET | /api/v1/authors/{id}/books | Retrieve books by author |

### Books API Testing

- Postman requests: 14
- Automated tests passed: 41
- Failed tests: 0
- Errors: 0

## 6. Project Integration - JFS-27 IT Helpdesk

The existing Ticket REST API was extended with JSON/XML
content negotiation and nested public comment resources.

### Implemented Features

- Ticket creation using JSON and XML.
- Ticket retrieval using JSON and XML.
- Status and priority filtering.
- Partial ticket updates using JSON and XML.
- Public comment creation.
- Public comment retrieval.
- Automatic comment ID generation.
- Parent ticket validation.
- Comment isolation between tickets.
- Comment author and content validation.
- Preservation of existing ticket business rules.

### Ticket API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/v1/tickets | Create ticket |
| GET | /api/v1/tickets | Retrieve and filter tickets |
| GET | /api/v1/tickets/{id} | Retrieve ticket |
| PATCH | /api/v1/tickets/{id} | Partially update ticket |
| POST | /api/v1/tickets/{id}/comments | Add public comment |
| GET | /api/v1/tickets/{id}/comments | Retrieve public comments |

## 7. HTTP Status Codes

| Status | Meaning |
|--------|---------|
| 200 | Successful retrieval or update |
| 201 | Resource created |
| 204 | Successful deletion without response body |
| 400 | Invalid request |
| 404 | Resource not found |
| 406 | Unsupported response representation |
| 409 | Conflict with existing business rules |
| 415 | Unsupported request media type |

## 8. Project Testing


Final collection execution:
- Total requests: 22
- Tests passed: 64/64
- Failed tests: 0
- Errors: 0

### Postman Collection

- Total requests: 22
- Configured automated tests: 64
- Initial execution: 59 tests passed, zero failures.
- Missing Request 02 test script identified and corrected.
- Updated collection verified with all 64 tests configured.

### Regression Testing

| Test Suite | Passed | Failed |
|------------|--------|--------|
| Day 15 Feature Test | 18 | 0 |
| Day 16 Feature Test | 7 | 0 |
| Day 17 Feature Test | 16 | 0 |
| Total | 41 | 0 |

### JUnit Testing

| Test Suite | Passed | Failed |
|------------|--------|--------|
| TicketServiceDevTests | 8 | 0 |
| TicketServiceProdTests | 5 | 0 |
| Total | 13 | 0 |

### Asynchronous Performance

- Sequential execution: 4.60 seconds
- Asynchronous execution: 2.10 seconds
- Observed execution speed improvement: 2.19x
- Observed execution time reduction: 54.35%

These measurements represent the recorded regression run
and are not a production performance benchmark.

## 9. Running the Books API

Navigate to daily-hands-on/BooksAPI.

Run:

    mvn clean compile
    mvn spring-boot:run

Base URL:

    http://localhost:8080/api/v1

## 10. Running the JFS-27 Ticket Service

Navigate to the JFS-27-IT-Helpdesk project root.

Run:

    mvn -pl ticket-service -am clean compile
    mvn -pl ticket-service spring-boot:run

Base URL:

    http://localhost:8081/api/v1

## 11. Postman Deliverables

The postman directory contains:

- day-29-books-api.postman_collection.json
- day-29-jfs27-ticket-api.postman_collection.json

Both collections use Postman Collection v2.1 format.

Collection variables are used to store dynamically
generated resource IDs during test execution.

## 12. Technical Evidence

The evidence directory contains:

1. 01-books-api-startup.png
2. 02-postman-json-response.png
3. 03-postman-xml-response.png
4. 04-postman-nested-resource.png
5. 05-postman-collection-run-results.png
6. 06-jfs27-ticket-service-startup.png
7. 07-jfs27-postman-collection-run-results.png
8. 08-jfs27-maven-build.png

## 13. Limitations

- Books, authors, tickets and comments use in-memory storage.
- Runtime data is lost when the application restarts.
- Database persistence is not integrated.
- Comment authors are supplied by the client.
- Authentication and authorization are not implemented.
- Public comments are stored separately from internal notes.
- Full internal-note access control is not yet implemented.
- Unsupported internal-comment flags are not explicitly rejected.
- API version 2 is not implemented.
- Comment creation does not provide an individual resource
  Location header because individual comment retrieval
  is not implemented.

## 14. Learning Outcomes

Successfully extended Spring Boot REST APIs with multiple
media representations, partial updates, nested resources,
validation and automated API testing.

Existing ticket management functionality was preserved
as demonstrated by the regression test results.

## 15. Git Commit

    day-29: restful-api-development