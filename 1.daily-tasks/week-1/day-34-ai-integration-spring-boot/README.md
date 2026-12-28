# Day 34 – AI Integration (Spring Boot)

## Training Overview

| Field | Details |
|---|---|
| Week | 6 |
| Sprint | 3 |
| Module | 6 – AI Integration |
| Project | JFS-27 IT Helpdesk |
| Language | Java 21 |
| Framework | Spring Boot 4.2.0 |
| AI Assistant | GitHub Copilot |
| Build Tool | Maven |
| Database | MySQL and H2 |

## 1. Objective

Learn how to generate Spring Boot REST API boilerplate using GitHub Copilot, review generated code against REST and validation standards, correct identified issues and independently verify application behaviour through automated testing.

## 2. Topics Covered

- AI-assisted Spring Boot development
- REST API generation
- Controller, service and repository generation
- DTO separation
- Bean Validation
- Constructor dependency injection
- Pagination and sorting
- Transaction management
- Database integrity handling
- Centralized exception handling
- Integration testing
- Regression testing
- Test database isolation
- Responsible AI usage

## 3. Daily Hands-on – Product CRUD API

A standalone Product CRUD REST API was generated using GitHub Copilot and improved after manual code review.

### Product Attributes

- ID
- Name
- Description
- Price
- Quantity

### REST Endpoints

| Method | Endpoint | Functionality | Success Status |
|---|---|---|---|
| POST | /api/products | Create product | 201 |
| GET | /api/products | Retrieve paginated products | 200 |
| GET | /api/products/{id} | Retrieve product by ID | 200 |
| PUT | /api/products/{id} | Update product | 200 |
| DELETE | /api/products/{id} | Delete product | 204 |

### Corrections

1. Added pagination.
2. Added service-level transaction boundaries.
3. Added product name length validation.
4. Added description length validation.
5. Added price precision validation.
6. Added positive identifier validation.

Additional improvements include Location headers, sorting and automated integration tests.

### Run Tests

From the Day 34 folder:

```powershell
cd daily-hands-on/product-crud-api
mvn clean test
```

Result: 12 tests passed with zero failures, errors or skipped tests.

## 4. Project Task – Knowledge Base Service

The Knowledge Base Service is implemented inside:

`2.project/JFS-27-IT-Helpdesk/kb-service/`

It provides knowledge article management functionality for the IT Helpdesk application.

Employees and support agents can use knowledge articles to access documented solutions for recurring IT problems.

### Architecture

```text
HTTP Request
     |
     v
KnowledgeArticleController
     |
     v
KnowledgeArticleService
     |
     v
KnowledgeArticleRepository
     |
     v
Database
```

Request DTOs validate incoming data, while response DTOs prevent direct exposure of JPA entities.

### Knowledge Article Attributes

- Article ID
- Author ID
- Title
- Content
- Status
- Created timestamp
- Updated timestamp

### Supported Article Statuses

- DRAFT
- PUBLISHED
- ARCHIVED

### REST Endpoints

| Method | Endpoint | Functionality | Success Status |
|---|---|---|---|
| POST | /api/articles | Create article | 201 |
| GET | /api/articles | Retrieve paginated articles | 200 |
| GET | /api/articles/{id} | Retrieve article | 200 |
| PUT | /api/articles/{id} | Update title and content | 200 |
| PATCH | /api/articles/{id}/status | Update article status | 200 |
| DELETE | /api/articles/{id} | Delete unlinked article | 204 |

### Error Responses

| HTTP Status | Meaning |
|---|---|
| 400 | Invalid request or validation failure |
| 404 | Article not found |
| 409 | Resource or database integrity conflict |

### Database Relationships

```text
APP_USER
    |
    | One-to-Many
    v
KB_ARTICLE
    |
    v
TICKET_KB_ARTICLE
    ^
    |
  TICKET
```

The Knowledge Base Service uses the existing KB_ARTICLE table.

The TICKET_KB_ARTICLE junction table maintains the many-to-many relationship between tickets and knowledge articles.

Articles linked to tickets cannot be deleted through the ordinary article deletion operation.

### Corrections

- Added pagination and structured page responses.
- Added article content length validation.
- Improved database integrity exception handling.
- Improved timestamp consistency using saveAndFlush.
- Added field-specific validation error responses.
- Added automated integration tests.

### Database Configuration

Production-style configuration uses MySQL with environment-based credentials.

- Database: jfs27_it_helpdesk_day32
- Service port: 8082
- Server address: 127.0.0.1
- Hibernate schema strategy: validate
- Production migration ownership: Ticket Service

Automated tests use an isolated H2 database in MySQL compatibility mode and a test-only SQL schema.

### Run Knowledge Base Tests

From the JFS-27-IT-Helpdesk project root:

```powershell
mvn -pl kb-service -am clean test
```

Result: 20 tests passed with zero failures, errors or skipped tests.

### Package Knowledge Base Service

```powershell
mvn -pl kb-service -am -DskipTests package
```

Copilot reported successful packaging of the ordinary module JAR and executable Spring Boot JAR.

## 5. Regression Testing

Existing Ticket Service tests were executed using an isolated H2 configuration.

```powershell
mvn -pl ticket-service -am clean test '-Dspring.datasource.url=jdbc:h2:mem:${random.uuid};MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=COMMENT;DB_CLOSE_DELAY=-1' '-Dspring.datasource.username=sa' '-Dspring.datasource.password='
```

Result: 26 tests passed with zero failures, errors or skipped tests.

The initial regression execution produced two failures associated with unexpected test records. Restoring UUID-based H2 database naming resolved the failures without changing existing Ticket Service code or test assertions.

## 6. Final Test Results

| Test Suite | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| Product CRUD API | 12 | 0 | 0 | 0 |
| Knowledge Base Service | 20 | 0 | 0 | 0 |
| Ticket Service Regression | 26 | 0 | 0 | 0 |
| Total | 58 | 0 | 0 | 0 |

All final test runs passed successfully.

## 7. Folder Structure

```text
day-34-ai-integration-spring-boot/
├── daily-hands-on/
│   ├── ai-generated-original/
│   └── product-crud-api/
├── project/
│   └── ai-generated-kb-original/
├── evidence/
│   ├── 01-copilot-initial-crud-generation.png
│   ├── 02-corrected-crud-test-results.png
│   ├── 03-copilot-kb-service-generation.png
│   ├── 04-kb-service-integration-test-results.png
│   └── 05-ticket-service-regression-test-results.png
├── AI-USAGE.md
└── README.md
```

The original AI-generated implementations are preserved for comparison with the corrected implementations.

## 8. Evidence

### Initial Product CRUD Generation

![Initial Product CRUD Generation](evidence/01-copilot-initial-crud-generation.png)

### Corrected Product CRUD Test Results

![Product CRUD Tests](evidence/02-corrected-crud-test-results.png)

### Knowledge Base Service Generation

![Knowledge Base Generation](evidence/03-copilot-kb-service-generation.png)

### Knowledge Base Integration Tests

![Knowledge Base Tests](evidence/04-kb-service-integration-test-results.png)

### Ticket Service Regression Tests

![Regression Tests](evidence/05-ticket-service-regression-test-results.png)

### Git Commit and Push

![Git Commit and Push](evidence/06-git-commit-and-push.png)

## 9. AI Usage and Review

The detailed AI usage log, identified issues, corrections, prompt summaries and verification results are documented in [AI-USAGE.md](AI-USAGE.md).

## 10. Learning Outcomes

- Understood how GitHub Copilot accelerates Spring Boot development.
- Learned to critically review AI-generated implementations.
- Identified missing REST, validation and persistence safeguards.
- Implemented pagination and structured response DTOs.
- Improved database integrity and exception handling.
- Verified functionality through integration testing.
- Understood regression testing and test data isolation.
- Learned that successful compilation does not guarantee correct application behaviour.
- Practiced responsible AI-assisted software development.

## 11. Remaining Limitations

- Live MySQL runtime compatibility remains unverified.
- H2 is not a complete replacement for MySQL integration testing.
- Authentication and authorization are not integrated into the Knowledge Base Service in this exercise.
- Additional production security, performance and concurrency testing are required.

## 12. Definition of Done

- [x] Generate a complete Product CRUD API using Copilot.
- [x] Review AI-generated code against REST and validation standards.
- [x] Identify and correct at least five issues.
- [x] Generate Knowledge Base Service boilerplate.
- [x] Review and correct Knowledge Base implementation.
- [x] Preserve original AI-generated implementations.
- [x] Execute automated integration tests.
- [x] Execute Ticket Service regression tests.
- [x] Document AI usage and review findings.
- [x] Capture required implementation and testing evidence.
- [x] Complete Git commit and push.

## 13. Required Commit Message

`day-34: ai-integration-spring-boot`