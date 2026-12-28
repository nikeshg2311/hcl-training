# AI Usage and Code Review Log – Day 34

## Training Details

- **Project:** JFS-27 IT Helpdesk
- **Week:** 6
- **Sprint:** 3
- **Module:** 6 – AI Integration (Spring Boot)
- **Day:** 34
- **AI Tool:** GitHub Copilot Chat – Agent Mode
- **Language:** Java 21
- **Framework:** Spring Boot 4.2.0
- **Build Tool:** Maven

## 1. Objective

Use GitHub Copilot to generate Spring Boot REST API boilerplate, critically review the generated implementation against REST and validation standards, identify and correct at least five issues, and verify the corrected implementation through automated testing.

AI was used as a development assistant rather than as a replacement for developer review and verification.

## 2. Daily Hands-on – Product CRUD API

### Initial AI Prompt Summary

Generate a complete Spring Boot Product CRUD REST API using Java 21, Maven, Spring Data JPA, Bean Validation and H2.

The Product entity contains:

- ID
- Name
- Description
- Price
- Quantity

Generate the entity, repository, service, controller, DTOs, exception handling and application configuration.

### Original AI-generated Implementation

The initial implementation compiled successfully and provided CRUD endpoints. However, compilation alone did not establish correctness, scalability or sufficient validation.

The original implementation was preserved in:

`daily-hands-on/ai-generated-original/`

### AI Code Review and Corrections

| ID | Identified Issue | Impact | Correction |
|---|---|---|---|
| P01 | Missing pagination | Unbounded database retrieval and increased memory usage | Introduced Pageable, PageRequest and pagination response DTO |
| P02 | Missing service transaction boundaries | Multi-step operations lacked explicit service-level transaction management | Added @Transactional and read-only transactions |
| P03 | Missing product name length validation | Values could exceed the database column length | Added @Size(max = 255) |
| P04 | Missing description length validation | Oversized descriptions could cause persistence failures | Added @Size(max = 2000) |
| P05 | Missing price precision validation | Price could exceed database precision or scale | Added @Digits(integer = 17, fraction = 2) |
| P06 | Missing positive ID validation | Invalid identifiers could reach the service layer | Added @Positive and appropriate HTTP 400 handling |

### Additional Improvements

- Added Location header for successful resource creation.
- Added deterministic pagination and sorting.
- Introduced a maximum page size of 100.
- Added automated integration tests.
- Preserved DTO separation and constructor dependency injection.
- Preserved appropriate REST methods and HTTP status codes.

### Correction Prompt Summary

Correct the six identified issues while preserving existing working functionality. Introduce pagination, transaction boundaries, database-compatible validation, positive ID validation, proper error handling and integration tests.

Do not modify the original AI-generated backup or unrelated project modules.

### Verification Result

Command:

`mvn clean test`

| Metric | Result |
|---|---:|
| Tests | 12 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build | SUCCESS |

## 3. Project Task – Knowledge Base Service

### Initial AI Prompt Summary

Generate the Knowledge Base Service boilerplate inside the existing JFS-27 IT Helpdesk multi-module Maven project.

Use the existing database schema and implement:

- Spring Boot application class
- KnowledgeArticle entity
- ArticleStatus enum
- Request and response DTOs
- JPA repository
- Service layer
- REST controller
- Centralized exception handling
- Maven and application configuration

Preserve existing production migrations and foreign key relationships.

Do not modify unrelated modules, connect to the existing MySQL database or hardcode database credentials.

### Initial Generation Result

- Java source files compiled: 13
- Maven compilation: SUCCESS
- Initial automated tests: Not available

Command:

`mvn -pl kb-service -am compile`

The original generated implementation was preserved in:

`project/ai-generated-kb-original/`

### Existing Good Practices

The initial AI-generated implementation correctly included:

- DTO separation
- Constructor dependency injection
- REST resource-based URLs
- Bean Validation
- Positive identifier validation
- Transactional service methods
- ArticleStatus enum
- Centralized exception handling
- Parameterized native queries
- Environment-based database credentials
- Hibernate schema validation configuration

These implementations were retained rather than unnecessarily rewritten.

### AI Code Review and Corrections

| ID | Identified Issue | Impact | Correction |
|---|---|---|---|
| KB01 | Missing pagination | Unrestricted article retrieval | Introduced Pageable, PageRequest and ArticlePageResponse |
| KB02 | Missing article content length validation | Oversized content could exceed database capacity | Added @Size(max = 16000) to create and update DTOs |
| KB03 | Foreign key concurrency gap | Concurrent database changes could cause unhandled integrity exceptions | Added explicit flushing and DataIntegrityViolationException handling |
| KB04 | Potential stale updatedAt response | Response could be constructed before Hibernate generated the updated timestamp | Introduced saveAndFlush before response mapping |
| KB05 | Generic validation responses | API consumers could not easily identify invalid fields | Added field-specific validation error details |
| KB06 | Missing automated tests | Runtime behaviour was not verified by compilation | Added H2-based Spring Boot integration tests |

### Correction Prompt Summary

Correct the six identified Knowledge Base issues.

Implement pagination, content validation, database integrity handling, timestamp consistency, detailed validation errors and automated integration tests.

Use an isolated H2 database with a test-only SQL schema containing the required tables and foreign key relationships.

Preserve existing production migrations, transaction boundaries, DTO separation and REST endpoints.

### Additional Improvements

- Added H2 and Spring Boot testing dependencies.
- Configured JUnit-compatible Maven test execution.
- Added test-only database configuration.
- Added a simplified SQL test schema.
- Configured ordinary and executable Spring Boot JAR packaging.
- Preserved production MySQL configuration and migration ownership.

### Verification Result

Command:

`mvn -pl kb-service -am clean test`

| Metric | Result |
|---|---:|
| Tests | 20 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build | SUCCESS |

Packaging was also reported successful by Copilot using:

`mvn -pl kb-service -am -DskipTests package`

Generated artifacts:

- kb-service-1.0-SNAPSHOT.jar
- kb-service-1.0-SNAPSHOT-boot.jar

## 4. Regression Testing

Existing Ticket Service tests were executed to verify that the Knowledge Base development had not introduced regressions.

### Initial Regression Failure

The initial regression command explicitly configured a fixed H2 database name.

Results:

- Tests: 26
- Passed: 24
- Failures: 2
- Errors: 0
- Skipped: 0

Failed tests:

- PaginationTests.filtersBeforePagingAndPreservesUnpagedRequests
- TicketServiceDevTests.initialTicketSummaryCorrect

Both failures involved unexpected additional ticket records.

### Diagnosis

The fixed H2 database name likely allowed different Spring application contexts to share test records, resulting in test data contamination.

This issue was associated with the regression execution configuration rather than an identified defect in the newly generated Knowledge Base code.

### Resolution

Restored the original random UUID-based H2 database naming strategy.

Corrected PowerShell command:

```powershell
mvn -pl ticket-service -am clean test '-Dspring.datasource.url=jdbc:h2:mem:${random.uuid};MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=COMMENT;DB_CLOSE_DELAY=-1' '-Dspring.datasource.username=sa' '-Dspring.datasource.password='
```

No existing Ticket Service source code or test assertions were modified.

### Final Regression Result

| Metric | Result |
|---|---:|
| Tests | 26 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Build | SUCCESS |

The successful rerun supports the test isolation diagnosis.

## 5. Final AI Review Summary

| Implementation | Identified Issues | Corrections |
|---|---:|---:|
| Product CRUD API | 6 | 6 |
| Knowledge Base Service | 6 | 6 |
| Total | 12 | 12 |

The six Product CRUD corrections independently satisfy the minimum requirement of identifying and fixing at least five AI-generated issues.

## 6. Final Testing Summary

| Test Suite | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| Product CRUD API | 12 | 0 | 0 | 0 |
| Knowledge Base Service | 20 | 0 | 0 | 0 |
| Ticket Service Regression | 26 | 0 | 0 | 0 |
| Total | 58 | 0 | 0 | 0 |

All final test runs completed successfully.

The test pass rate is 100%. This does not represent code coverage.

## 7. Evidence

1. `evidence/01-copilot-initial-crud-generation.png`
2. `evidence/02-corrected-crud-test-results.png`
3. `evidence/03-copilot-kb-service-generation.png`
4. `evidence/04-kb-service-integration-test-results.png`
5. `evidence/05-ticket-service-regression-test-results.png`

## 8. Responsible AI Usage

- Reviewed AI-generated code before accepting it as complete.
- Preserved original generated implementations for comparison.
- Identified actual implementation issues.
- Retained correctly generated code.
- Provided targeted correction prompts.
- Independently executed automated tests.
- Investigated regression failures without weakening test assertions.
- Verified corrected source code and repository changes.
- Avoided hardcoded credentials and unnecessary database operations.
- Documented remaining limitations.

## 9. Remaining Limitations

- Live MySQL startup and schema validation have not been exercised.
- H2 tests do not establish complete MySQL compatibility.
- Authentication and authorization integration remain outside the Day 34 scope.
- The article content limit of 16000 is an application-level design choice.
- Full production concurrency behaviour has not been independently established.
- Additional security, performance and production hardening are required.

## 10. Conclusion

GitHub Copilot accelerated Spring Boot boilerplate generation. However, developer review was necessary to identify scalability, validation, persistence, error handling and testing gaps.

Twelve issues were identified and addressed across the two implementations. Independent testing resulted in 58 successful tests across the Product CRUD API, Knowledge Base Service and existing Ticket Service.

The Day 34 AI integration and code review objectives were achieved.