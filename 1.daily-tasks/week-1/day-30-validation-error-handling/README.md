# Day 30 - Validation & Error Handling

## 1. Training overview

Week 5, Sprint 3, Module 6. The repository keeps the daily work under week-1.
The exercise extends the Day 29 Books API in a separate [BooksAPI](daily-hands-on/BooksAPI) folder.
The project integration extends the [JFS-27 ticket service](../../../2.project/JFS-27-IT-Helpdesk/ticket-service).

## 2. Learning objectives and tools

Use Java 21, Maven, Spring Boot 4.2.0, Spring MVC and Jakarta Bean Validation to catch
invalid input before a write. Use JUnit, MockMvc and Postman to check HTTP status,
response content and whether a rejected update changed stored data.

## 3. How validation works

1. Spring reads the body into a request DTO. A broken JSON document fails at this stage.
2. @Valid asks the validation provider to check constraints on the DTO.
3. @NotBlank rejects missing or whitespace-only text. @Size limits length.
   @Positive checks the price and @NotNull makes it mandatory on a full write.
4. A custom constraint pairs an annotation with a ConstraintValidator for a domain rule.
5. @RestControllerAdvice centralizes error handling. The client receives a Spring
   ProblemDetail with an errors array of field and message pairs, in application/problem+json.

Validation groups select different rules for different operations. Here, separate full and
partial request records already express those differences, so both use the default group.
@Email checks an email address and @Future checks a time after now. Neither fits a person's
display name or a server-generated timestamp.

## 4. Books API hands-on

Paths below use http://127.0.0.1:8080/api/v1 as the base.

| Method and path | Expected behavior |
| --- | --- |
| POST /books | Create a book and return 201 with its ID and Location |
| PUT /books/{id} | Replace the book using a complete request |
| PATCH /books/{id} | Change supplied fields and keep the other values |
| GET /books and GET /books/{id} | List or retrieve books |
| GET /authors/{id}/books | List an author's books |
| DELETE /books/{id} | Remove a book and return 204 |

BookController validates BookRequest and BookPatchRequest. Title and author allow up to
255 and 150 characters respectively. The service also rejects non-finite prices and empty updates.
Book, BookMapper and BookResponse carry ISBN through storage and retrieval.

[ValidIsbn](daily-hands-on/BooksAPI/src/main/java/com/hcl/training/booksapi/validation/ValidIsbn.java)
and [IsbnValidator](daily-hands-on/BooksAPI/src/main/java/com/hcl/training/booksapi/validation/IsbnValidator.java)
support ISBN-10 and ISBN-13. ISBN is optional for older clients. When supplied, it may contain
spaces or hyphens. ISBN-10 uses descending weights from 10 to 1 and a sum divisible by 11.
A final X represents ten. ISBN-13 starts with 978 or 979 and uses alternating weights of 1
and 3 with a sum divisible by 10. A checksum cannot establish that a publisher issued a number.

## 5. Project integration

The ticket API validates ticket creation, partial updates and public comments.
[Integration notes](project/VALIDATION-ERROR-HANDLING.md) explain the priority rule,
the files involved and the handling of missing tickets and closed-ticket conflicts.

## 6. Error response samples

The [14 captured responses](evidence/error-response-samples.json) include the method,
URL, request body where applicable, media type and actual response. For example, sending
9780306406158 as an ISBN produced HTTP 400 with the following body.

~~~json
{
  "detail": "Request validation failed",
  "status": 400,
  "title": "Bad Request",
  "errors": [
    { "field": "isbn", "message": "must be a valid ISBN-10 or ISBN-13" }
  ]
}
~~~

## 7. Reproduce the checks

From the repository root, run each block in its own PowerShell terminal.

~~~powershell
Set-Location 1.daily-tasks/week-1/day-30-validation-error-handling/daily-hands-on/BooksAPI
mvn package
java -jar target/books-api-0.0.1-SNAPSHOT.jar
~~~

~~~powershell
Set-Location 2.project/JFS-27-IT-Helpdesk
mvn clean package
java -cp ticket-service/target/classes app.Day15FeatureTest
java -cp ticket-service/target/classes app.Day16FeatureTest
java -cp ticket-service/target/classes app.Day17FeatureTest
mvn -f ticket-service/pom.xml spring-boot:run
~~~

Import the [Postman v2.1 collection](postman/day-30.postman_collection.json).
Select No Environment and run all 23 requests in order, once, with zero delay.
Requests 01 and 11 save the generated bookId and ticketId. The collection removes
its test book and leaves the test ticket closed. Both APIs use in-memory storage,
so restarting an application discards changes made during that run.

## 8. Verified results and deliverables

| Check | Recorded result |
| --- | --- |
| Books API | 7 JUnit tests passed |
| Ticket service | 8 development, 5 production and 5 validation tests passed |
| Feature regression checks | Day 15 passed 18, Day 16 passed 7, Day 17 passed 16 |
| [JFS-27 build](evidence/01-jfs27-maven-build.png) | Parent and all four modules succeeded |
| Live HTTP checks | 23 passed, including 12 invalid requests returning 400 and no 500 responses |
| [Postman runner](evidence/02-postman-collection-run-results.png) | 59 passed, 0 failed, 0 skipped, 0 errors |

The tests cover invalid checksums, blank fields, malformed JSON, invalid IDs, empty
updates, partial updates, missing resources and conflicts. The HTTP results apply
to the tested cases. The Day 30 collection exercises JSON. XML success routes remain
in the controllers and errors use problem JSON.

## 9. Learning outcome and submission

A client can correct several invalid fields in one attempt. A failed PATCH leaves the
existing ticket unchanged. An expected HTTP 400 counts as a passing test when the
response contains the correct status and field errors.

Required commit message is `day-30: validation-error-handling`.
Git submission evidence uses `03-git-commit-push.png` in the evidence folder.
