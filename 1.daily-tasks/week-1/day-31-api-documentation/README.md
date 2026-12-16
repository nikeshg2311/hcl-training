# Day 31 - API Documentation

## 1. Training overview

Week 6, Sprint 3, Module 6. Daily submissions stay under week-1 in this repository.
The exercise documents the Day 30 Books API and the JFS-27 ticket service. The goal
is to let another developer discover an operation, build a valid request and handle
its possible responses without first reading the controller source.

## 2. Deliverables and local links

| Service | Interactive documentation | Live specification | Saved specification |
| --- | --- | --- | --- |
| Books | [Swagger UI](http://127.0.0.1:8090/swagger-ui/index.html) | [JSON](http://127.0.0.1:8090/v3/api-docs) | [openapi.json](daily-hands-on/openapi.json) |
| JFS-27 | [Swagger UI](http://127.0.0.1:8091/swagger-ui/index.html) | [JSON](http://127.0.0.1:8091/v3/api-docs) | [openapi.json](project/openapi.json) |

The links use loopback and require the servers below. The port overrides keep the
Day 31 instances separate from the default Books and ticket ports of 8080 and 8081.
Each export uses the address from which it was fetched.

## 3. Concepts and tools

Java 21, Maven, Spring Boot 4.2.0, springdoc-openapi 3.3.0, Swagger UI, MockMvc
and the Python openapi-spec-validator CLI support this exercise.

- OpenAPI describes an HTTP contract in JSON or YAML. Swagger UI renders it and can
  send requests. The openapi field identifies the specification version, while
  info.version identifies the application's API version.
- Contract-first development writes the specification before implementation. This
  exercise uses code-first generation because both Spring MVC applications already exist.
- @Operation explains a method. @Parameter describes an input in a URL. @ApiResponse
  documents one status code. @Schema describes a model and @ExampleObject supplies
  a specific example, such as a response for an invalid ISBN.
- Read paths first. Choose a method and inspect parameters, requestBody and responses.
  Follow a $ref into components.schemas to find shared models and example values.
- A validator checks the structure of the contract. MVC tests and live checks verify
  what the application actually publishes.

## 4. Books hands-on

The [Books project](daily-hands-on/BooksAPI) contains a separate copy of the previous
exercise's source and Maven configuration. BookController and AuthorController
document the routes below. Paths are relative to /api/v1.

| Operation | Example | Success | Input and resource errors |
| --- | --- | --- | --- |
| GET /books | /books?title=Java | 200 list | No required parameters |
| GET /books/{id} | /books/1 | 200 book | 400, 404 |
| POST /books | BookRequest with ISBN 9780306406157 | 201 created | 400 |
| PUT /books/{id} | Replace /books/1 with BookRequest | 200 book | 400, 404 |
| PATCH /books/{id} | Update price with {"price":249} | 200 book | 400, 404 |
| DELETE /books/{id} | Use the ID returned by POST | 204 empty body | 400, 404 |
| GET /authors/{id}/books | /authors/1/books | 200 list | 400, 404 |

BookRequest, BookPatchRequest and BookResponse supply reusable examples. ApiProblem
models the existing JSON error envelope. BooksApiApplication adjusts the generated
nonblank regex for portability. OpenApiTests checks the published contract.
The API still accepts JSON and XML on the original content-negotiated routes.
The examples focus on JSON. A 204 response has no body to illustrate, so the DELETE
operation provides a request parameter example.

## 5. Project integration

See the [integration notes](project/API-DOCUMENTATION.md) for the nine JFS-27
operations, controller and DTO changes, error responses and usage examples.

## 6. Build and run

Start each block in a separate PowerShell terminal from the repository root.

~~~powershell
Set-Location 1.daily-tasks/week-1/day-31-api-documentation/daily-hands-on/BooksAPI
mvn package
java -jar target/books-api-0.0.1-SNAPSHOT.jar --server.port=8090
~~~

~~~powershell
Set-Location 2.project/JFS-27-IT-Helpdesk
mvn clean package
java -cp ticket-service/target/classes app.Day15FeatureTest
java -cp ticket-service/target/classes app.Day16FeatureTest
java -cp ticket-service/target/classes app.Day17FeatureTest
mvn -f ticket-service/pom.xml spring-boot:run "-Dspring-boot.run.arguments=--server.port=8091"
~~~

## 7. Export and validate

From the repository root in another terminal, use the following commands to refresh
the snapshots. Use Python 3 with openapi-spec-validator installed in the active environment.

~~~powershell
Set-Location 1.daily-tasks/week-1/day-31-api-documentation
Invoke-WebRequest http://127.0.0.1:8090/v3/api-docs -OutFile daily-hands-on/openapi.json
Invoke-WebRequest http://127.0.0.1:8091/v3/api-docs -OutFile project/openapi.json
python -m openapi_spec_validator --schema 3.0 daily-hands-on/openapi.json project/openapi.json
~~~

The first validation attempt caught Java-specific inline flags in PATCH patterns.
The generated schemas now use a portable non-whitespace check and a status enum.
The runtime Bean Validation constraints remain unchanged.

## 8. Results and evidence

| Verification | Result |
| --- | --- |
| [OpenAPI CLI validation](evidence/01-openapi-validation.png) | Both OpenAPI 3.0.1 exports passed and matched the live specifications |
| [Books Swagger UI](evidence/02-books-swagger-ui.png) | 7 of 7 operations documented |
| [JFS-27 Swagger UI](evidence/03-jfs27-swagger-ui.png) | 9 of 9 operations documented |
| [Ticket creation responses](evidence/04-swagger-request-response-examples.png) | Swagger displays the 201 JSON example and the 400 priority error |
| [Full Maven build](evidence/05-jfs27-maven-build.png) | Parent and four modules succeeded in 40.593 seconds |
| Books JUnit | 8 passed, including the new OpenAPI test |
| Ticket JUnit | 19 passed, including the new OpenAPI test |
| Regression checks | Day 15 passed 18, Day 16 passed 7 and Day 17 passed 16 |

The checks resolved examples from the operation or its referenced schema and verified
the response status in each error example. The DELETE example uses an ID and a bodyless
204 response. These checks cover documentation and existing behavior. The CLI does
not execute every example against the running applications.

## 9. Learning outcome and submission

A client can now find the required fields, copy an example and distinguish success
from a validation, lookup or business-rule error. Regenerate both JSON files after
changing the API. The exported documents are snapshots of the running applications.

The implementation commit uses `day-31: api-documentation`.
The separate Git evidence commit uses `evidence/06-git-commit-push.png`.
