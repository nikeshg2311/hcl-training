# Day 27 – Bad REST Endpoint Design Review

## 1. Objective

Identify, critique and correct 10 poorly designed REST API endpoints for a school library management system.

The review focuses on HTTP methods, resource naming, API versioning, nesting, idempotency, statelessness and appropriate HTTP status codes.

## 2. Endpoint Review Summary

| No. | Bad Endpoint | Corrected Endpoint | Success Code |
|---|---|---|---|
| 1 | GET /deleteBook?id=5 | DELETE /api/v1/books/5 | 204 |
| 2 | GET /getAllBooks | GET /api/v1/books | 200 |
| 3 | POST /addBook | POST /api/v1/books | 201 |
| 4 | GET /book/101 | GET /api/v1/books/101 | 200 |
| 5 | POST /updateBook/101 | PUT /api/v1/books/101 | 200 |
| 6 | PUT /changeBookTitle/101 | PATCH /api/v1/books/101 | 200 |
| 7 | GET /borrowBook?bookId=101&studentId=201 | POST /api/v1/loans | 201 |
| 8 | GET /returnBook?loanId=501 | PATCH /api/v1/loans/501 | 200 |
| 9 | GET /getStudentLoans?studentId=201 | GET /api/v1/students/201/loans | 200 |
| 10 | GET /cancelReservation?id=301 | PATCH /api/v1/reservations/301 | 200 |

## 3. Detailed Endpoint Critique

### Case 1 – Deleting a Book Using GET

Bad endpoint:

    GET /deleteBook?id=5

Problems:

- GET is a safe method and should not delete resources.
- The URL contains an action verb.
- The resource identifier is passed as a query parameter for a specific resource operation.
- API versioning is missing.
- Browser prefetching or automated crawlers could unintentionally trigger deletion.

Corrected endpoint:

    DELETE /api/v1/books/5

Expected response:

    HTTP/1.1 204 No Content

Possible errors:

- 401: Authentication required.
- 403: User does not have deletion permission.
- 404: Book does not exist.
- 409: Existing loans or reservations prevent deletion.
- 500: Unexpected server error.

Principle applied: Safe methods, resource naming and idempotency.

Repeating the DELETE request must not recreate or otherwise modify the deleted resource.

### Case 2 – Action-Based Collection Retrieval

Bad endpoint:

    GET /getAllBooks

Problems:

- The URL contains the action getAllBooks.
- API versioning is missing.
- The resource naming convention is inconsistent.

Corrected endpoint:

    GET /api/v1/books

Expected response:

    HTTP/1.1 200 OK

    {
      "content": [],
      "page": 0,
      "size": 20,
      "totalElements": 0
    }

An empty collection is returned with 200 OK rather than 404 Not Found.

Principle applied: Resource-oriented URLs and collection response conventions.

### Case 3 – Creating a Book Using an Action-Based URL

Bad endpoint:

    POST /addBook

Problems:

- The URL uses the action addBook.
- API versioning is missing.
- Resource naming is inconsistent.

Corrected endpoint:

    POST /api/v1/books

Request body:

    {
      "title": "Introduction to Java",
      "author": "Sample Author",
      "isbn": "9780134685991",
      "categoryId": 3,
      "totalCopies": 5
    }

Expected response:

    HTTP/1.1 201 Created
    Location: /api/v1/books/101

Possible errors:

- 400: Malformed JSON.
- 401: Authentication