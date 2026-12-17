# Assignment 6 — Student Records API

A Spring Boot REST service for registering students and updating their course and contact details.

## Run locally

Use JDK 21 and Maven 3.9 or later. From the repository root in PowerShell, run

```powershell
Set-Location assignments/assignment-6
mvn clean package
java -jar target/student-api-1.0.0.jar
```

Open [Swagger UI](http://127.0.0.1:8086/swagger-ui/index.html) and expand **Students**.
Execute POST first and copy the returned ID for the other operations.
The in-memory H2 database starts empty each time. Stop the service with Ctrl+C.

## API guide

Use JSON for request and response bodies. The [OpenAPI document](openapi.json) includes schemas, examples and response codes. The running application publishes [the live specification](http://127.0.0.1:8086/v3/api-docs).

| Method | Path | Success | Behavior |
| --- | --- | --- | --- |
| POST | /api/students | 201 | Creates a student and returns a Location header |
| GET | /api/students | 200 | Lists students in ID order, including an empty list |
| GET | /api/students/{id} | 200 | Returns one student |
| PUT | /api/students/{id} | 200 | Replaces all three editable fields |
| PATCH | /api/students/{id} | 200 | Updates supplied fields and preserves the rest |
| DELETE | /api/students/{id} | 204 | Removes the student and returns an empty body |

### Example registration

POST and PUT require all three fields. Name and course must contain text and allow up to 100 characters. Email must be valid, unique ignoring case and at most 254 characters.

```json
{
  "name": "Asha Rao",
  "email": "asha@example.org",
  "course": "Java"
}
```

A successful registration returns the saved fields and a generated ID.

```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.org",
  "course": "Java"
}
```

To change only the course, PATCH `/api/students/1` with `{"course":"Spring Boot"}`.
PATCH rejects empty objects, unknown fields and explicit nulls.

Errors include a numeric `status`, a `message` and an `errors` object keyed by field.
Invalid input returns 400, a missing student returns 404 and a duplicate email returns 409.
See the [recorded HTTP exchanges](endpoint-evidence.md) for full examples.

## Architecture

Spring injects the service into the controller and the repository into the service through constructors.

- [StudentController](src/main/java/com/hcl/students/controller/StudentController.java) maps HTTP methods, validates request DTOs with `@Valid` and documents the API with Springdoc.
- [DTOs](src/main/java/com/hcl/students/dto) separate full requests, partial updates, responses and errors. Only the server assigns IDs.
- [StudentService](src/main/java/com/hcl/students/service/StudentService.java) looks up records, applies updates inside transactions and maps entities to responses. JPA saves changes to managed entities when the transaction commits.
- [StudentRepository](src/main/java/com/hcl/students/repository/StudentRepository.java) uses Spring Data JPA to store the [Student entity](src/main/java/com/hcl/students/entity/Student.java) in the H2 students table. A unique constraint protects the normalized email.
- [ApiExceptionHandler](src/main/java/com/hcl/students/error/ApiExceptionHandler.java) uses `@ControllerAdvice` and `@ExceptionHandler` to convert validation, input, lookup and conflict errors into JSON.

## Reproduce the evidence

Run `mvn test` for the [MockMvc integration tests](src/test/java/com/hcl/students/StudentApiTest.java).
After packaging, with port 8086 free, run `python verify.py` using Python 3.
This optional script starts the JAR, checks Swagger UI and the six operations, writes
[openapi.json](openapi.json) and [endpoint-evidence.md](endpoint-evidence.md), then stops its server.
Python is only needed to regenerate these files.
