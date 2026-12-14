# Day 27 – School Library REST API Design

## 1. Objective

Design a RESTful API for a school library management system using standardized HTTP methods, resource naming, API versioning and appropriate HTTP status codes.

## 2. System Overview

The school library management system manages books, registered students, borrowing, returns, reservations and book categories.

### User Roles

- Librarian: Manages books, students, loans and categories.
- Student: Browses books, views personal loans and creates reservations.

## 3. API Design Standards

- Base URL: /api/v1
- Request format: JSON
- Response format: JSON
- Resource names use plural nouns.
- Multi-word resource names use lowercase kebab-case.
- HTTP methods represent resource operations.
- GET requests do not modify resources.
- Resource relationships are represented through appropriate nesting.
- Protected endpoints require authentication and authorization.
- Successful resource creation returns 201 Created with a Location header.
- Successful deletion returns 204 No Content without a response body.
- Collection endpoints return 200 OK with an empty collection when no matching records exist.

## 4. Resource Identification

| Resource | Identifier | Description |
|---|---|---|
| Books | bookId | Library book information |
| Students | studentId | Registered library members |
| Loans | loanId | Book borrowing and return records |
| Reservations | reservationId | Book reservation records |
| Categories | categoryId | Book classification |

## 5. Books API

| Method | Endpoint | Request | Response | Success | Possible Errors |
|---|---|---|---|---|---|
| GET | /api/v1/books | Pagination and filters | Book collection | 200 | 400, 401, 500 |
| GET | /api/v1/books/{bookId} | Book ID | Book details | 200 | 401, 404, 500 |
| POST | /api/v1/books | Title, author, ISBN, categoryId, totalCopies | Created book | 201 | 400, 401, 403, 409, 422, 500 |
| PUT | /api/v1/books/{bookId} | Complete editable book representation | Updated book | 200 | 400, 401, 403, 404, 409, 422, 500 |
| PATCH | /api/v1/books/{bookId} | Selected editable fields | Updated book | 200 | 400, 401, 403, 404, 409, 422, 500 |
| DELETE | /api/v1/books/{bookId} | Book ID | No response body | 204 | 401, 403, 404, 409, 500 |

Book deletion is permitted only when existing loan and reservation records do not prevent removal.

## 6. Students API

| Method | Endpoint | Request | Response | Success | Possible Errors |
|---|---|---|---|---|---|
| GET | /api/v1/students | Pagination | Student collection | 200 | 400, 401, 403, 500 |
| GET | /api/v1/students/{studentId} | Student ID | Student details | 200 | 401, 403, 404, 500 |
| POST | /api/v1/students | Name, email, className | Created student | 201 | 400, 401, 403, 409, 422, 500 |
| PATCH | /api/v1/students/{studentId} | Selected editable fields | Updated student | 200 | 400, 401, 403, 404, 409, 422, 500 |
| GET | /api/v1/students/{studentId}/loans | Student ID, pagination | Student loan collection | 200 | 400, 401, 403, 404, 500 |

Students can access their own permitted records. Librarians can access records according to their assigned permissions.

## 7. Loans API

| Method | Endpoint | Request | Response | Success | Possible Errors |
|---|---|---|---|---|---|
| GET | /api/v1/loans | Status and pagination filters | Loan collection | 200 | 400, 401, 403, 500 |
| GET | /api/v1/loans/{loanId} | Loan ID | Loan details | 200 | 401, 403, 404, 500 |
| POST | /api/v1/loans | Book ID, student ID | Created loan | 201 | 400, 401, 403, 404, 409, 422, 500 |
| PATCH | /api/v1/loans/{loanId} | Status: RETURNED | Updated loan | 200 | 400, 401, 403, 404, 409, 422, 500 |
| GET | /api/v1/books/{bookId}/loans | Book ID, pagination | Book loan collection | 200 | 400, 401, 403, 404, 500 |

Loan creation represents borrowing a book.

Returning a book is represented as a loan status update rather than an action-based URL.

Historical loan records are retained for accountability.

## 8. Reservations API

| Method | Endpoint | Request | Response | Success | Possible Errors |
|---|---|---|---|---|---|
| GET | /api/v1/reservations | Status and pagination filters | Authorized reservation collection | 200 | 400, 401, 500 |
| GET | /api/v1/reservations/{reservationId} | Reservation ID | Reservation details | 200 | 401, 403, 404, 500 |
| POST | /api/v1/reservations | Book ID | Created reservation | 201 | 400, 401, 404, 409, 422, 500 |
| PATCH | /api/v1/reservations/{reservationId} | Status: CANCELLED | Updated reservation | 200 | 400, 401, 403, 404, 409, 422, 500 |

The authenticated student identity is obtained from the authentication context when creating a reservation.

Cancellation changes the reservation status instead of permanently deleting its history.

## 9. Categories API

| Method | Endpoint | Request | Response | Success | Possible Errors |
|---|---|---|---|---|---|
| GET | /api/v1/categories | None | Category collection | 200 | 401, 500 |
| GET | /api/v1/categories/{categoryId}/books | Category ID, pagination | Books in category | 200 | 400, 401, 404, 500 |
| POST | /api/v1/categories | Category name | Created category | 201 | 400, 401, 403, 409, 422, 500 |
| PATCH | /api/v1/categories/{categoryId} | Category name | Updated category | 200 | 400, 401, 403, 404, 409, 422, 500 |
| DELETE | /api/v1/categories/{categoryId} | Category ID | No response body | 204 | 401, 403, 404, 409, 500 |

A category cannot be deleted while books still reference it.

## 10. Filtering, Sorting and Pagination

Example:

    GET /api/v1/books?categoryId=3&available=true&page=0&size=20&sort=title,asc

- categoryId: Filters books by category.
- available: Filters books by availability.
- page: Zero-based page number.
- size: Number of records per page.
- sort: Sorting field and direction.

Invalid pagination values or unsupported sorting fields return 400 Bad Request.

## 11. Sample Request and Response

### Create a Book

    POST /api/v1/books
    Content-Type: application/json
    Authorization: Bearer <access-token>

Request:

    {
      "title": "Introduction to Java",
      "author": "Sample Author",
      "isbn": "9780134685991",
      "categoryId": 3,
      "totalCopies": 5
    }

Response:

    HTTP/1.1 201 Created
    Location: /api/v1/books/101

    {
      "bookId": 101,
      "title": "Introduction to Java",
      "author": "Sample Author",
      "isbn": "9780134685991",
      "categoryId": 3,
      "totalCopies": 5,
      "availableCopies": 5
    }

The book metadata is illustrative training data.

### Borrow a Book

    POST /api/v1/loans

Request:

    {
      "bookId": 101,
      "studentId": 201
    }

Response:

    HTTP/1.1 201 Created
    Location: /api/v1/loans/501

    {
      "loanId": 501,
      "bookId": 101,
      "studentId": 201,
      "status": "BORROWED",
      "borrowedDate": "2026-12-14",
      "dueDate": "2026-12-28"
    }

If no copies are available, the server returns 409 Conflict.

### Return a Book

    PATCH /api/v1/loans/501

Request:

    {
      "status": "RETURNED"
    }

Response:

    HTTP/1.1 200 OK

    {
      "loanId": 501,
      "bookId": 101,
      "studentId": 201,
      "status": "RETURNED",
      "returnedDate": "2026-12-20"
    }

Repeating the same return request must not increase available copies more than once.

## 12. Error Response Design

Example: Requested book does not exist.

    HTTP/1.1 404 Not Found

    {
      "status": 404,
      "error": "Not Found",
      "message": "Book 999 does not exist",
      "path": "/api/v1/books/999"
    }

Error responses should not expose stack traces, database credentials or sensitive internal implementation details.

## 13. HTTP Method Properties

| Method | Safe | Idempotent |
|---|---|---|
| GET | Yes | Yes |
| POST | No | Not guaranteed |
| PUT | No | Yes |
| PATCH | No | Not guaranteed |
| DELETE | No | Yes |

## 14. Statelessness

Each protected request carries its own authentication information.

The server does not depend on conversational session state from previous requests to process the current request.

Persistent library records may still be stored in a database.

## 15. HATEOAS Awareness

Example book representation:

    {
      "bookId": 101,
      "title": "Introduction to Java",
      "_links": {
        "self": {
          "href": "/api/v1/books/101"
        },
        "loans": {
          "href": "/api/v1/books/101/loans"
        }
      }
    }

Links allow authorized clients to discover related resources.

## 16. Design Summary

| Resource | Endpoint Count |
|---|---|
| Books | 6 |
| Students | 5 |
| Loans | 5 |
| Reservations | 4 |
| Categories | 5 |
| Total | 25 |

## 17. Scope and Conclusion

This document defines 25 proposed REST API operations for a school library management system.

The design demonstrates resource-oriented URLs, plural nouns, nesting, versioning, HTTP methods, status codes, statelessness, idempotency and HATEOAS awareness.

The endpoints and sample responses are design specifications, not implemented or runtime-tested APIs. Authentication infrastructure, database implementation and detailed concurrency handling are outside the scope of this design exercise.