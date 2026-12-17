# Day 33 — Spring Data JPA, Part 2

Week 6, Sprint 3, Module 6. This submission builds on Day 32 in the existing week-1 folder.
The two goals are to keep list queries bounded as pages grow and to prove that an
earlier write rolls back if a later operation fails.

## Deliverables

- [Books API](daily-hands-on/BooksAPI) with author relationships, sorted pages and atomic borrowing
- [JFS-27 service integration](project/JPA-INTEGRATION.md) with ticket relationships, sorted pages and versioned batch updates
- [Postman collection](postman/day-33.postman_collection.json) and [Newman HTTP results](evidence/02-newman-run.txt)
- [Hibernate statistics and rollback checks](show-test-evidence.py)

## Books API

The controller validates DTOs. BookService owns the transaction, calls BookRepository
and maps the results to BookResponse. The response still includes the author's name.

| Source | Responsibility |
| --- | --- |
| [Book](daily-hands-on/BooksAPI/src/main/java/com/hcl/training/booksapi/entity/Book.java) | Owns the lazy many-to-one association using the existing books.author foreign key to authors.name. Holds the version and borrower. |
| [Author](daily-hands-on/BooksAPI/src/main/java/com/hcl/training/booksapi/entity/Author.java) | Exposes the inverse one-to-many collection through mappedBy. Removing a book does not cascade a delete to its shared author. |
| [BookRepository](daily-hands-on/BooksAPI/src/main/java/com/hcl/training/booksapi/repository/BookRepository.java) | Fetches authors with their books using a JPQL fetch join. The separate count query excludes the fetch join. |
| [BookService](daily-hands-on/BooksAPI/src/main/java/com/hcl/training/booksapi/service/BookService.java) | Updates managed entities, preserves borrowing state on edits and handles all requested loans in one transaction. |
| [V2 migration](daily-hands-on/BooksAPI/src/main/resources/db/migration/V2__borrowing.sql) | Adds a version initialized to zero and a nullable borrower to existing rows. |

### List operations

Use GET on either path. Both return arrays to preserve earlier clients. The
`X-Total-Count` header reports the matching count for ordinary pages.

| Example | Filters | Allowed sort fields |
| --- | --- | --- |
| `/api/v1/books?author=gosling&page=0&size=5&sort=price,desc` | title, author | id, title, price, author.name |
| `/api/v1/tickets?priority=HIGH&page=0&size=5&sort=createdAt,desc` | status, priority | id, title, status, priority, createdAt |

Page numbers begin at zero. Supplying only page uses size 20. Supplying only size
uses the first page. Sizes range from 1 to 100. With both omitted, the API returns
all matches. Sorting defaults to ascending ID. Other sorts use ID to break ties.
Unrecognized sort fields and invalid directions return HTTP 400.

### Reproduce the rollback

1. Create two books with POST `/api/v1/books`. Use distinct titles and a body such as
   `{"title":"Java A","author":"Sam","price":100}`. Record both IDs and versions.
2. Borrow B using POST `/api/v1/books/borrow`. The following example assumes B has ID 42
   and version 0. Replace the sample values with the returned values.

```json
{"borrower":"Sam","books":[{"id":42,"version":0}]}
```

3. Retry with B's old version to see HTTP 409. For the rollback test use the current
   version of B after the successful loan. Submit A first and the borrowed B second.

```json
{"borrower":"Ravi","books":[{"id":41,"version":0},{"id":42,"version":1}]}
```

4. The service flushes the change to A. B is already borrowed, so a runtime exception
   returns 409. GET A again. Its borrower is still null and its version is unchanged.
   The service accepts 1 to 50 items. A missing book returns 404.

The Postman collection sets IDs automatically. Its demo uses newly created rows with
initial version 0 and the first successful update advances the version to 1.

## Run and test

Use Java 21, Maven, Spring Boot 4.2.0 and MySQL 8.0.44. Use the Day 32 training
schemas or create them using [the setup SQL](../day-32-spring-data-jpa/sql/create-databases.sql).
Both applications retain the Day 32 environment variable names and Flyway histories.
Flyway applies pending migrations on startup. Use dedicated training databases,
since the HTTP checks create persistent records. No credentials are committed.

From the repository root in PowerShell run the following commands. Maven tests
use H2 in MySQL mode. Python 3 reads the generated Surefire XML.

```powershell
$day = '1.daily-tasks/week-1/day-33-spring-data-jpa'
mvn -f "$day/daily-hands-on/BooksAPI/pom.xml" clean package
Push-Location 2.project/JFS-27-IT-Helpdesk
mvn clean package
java -cp ticket-service/target/classes app.Day15FeatureTest
java -cp ticket-service/target/classes app.Day16FeatureTest
java -cp ticket-service/target/classes app.Day17FeatureTest
Pop-Location
python "$day/show-test-evidence.py"
```

In two terminals at the repository root set the connection values. Default MySQL
host and port are 127.0.0.1 and 3306. Set DAY32_HOST or DAY32_PORT for other
installations. This verification used the private local instance on port 3332.

```powershell
$login = Get-Credential -Message 'Training MySQL account'
$env:DAY32_USER = $login.UserName
$env:DAY32_PASSWORD = $login.GetNetworkCredential().Password
```

Start one command per terminal. The collection uses ports 8090 and 8091.

```powershell
java -jar 1.daily-tasks/week-1/day-33-spring-data-jpa/daily-hands-on/BooksAPI/target/books-api-0.0.1-SNAPSHOT.jar --server.port=8090
java -jar 2.project/JFS-27-IT-Helpdesk/ticket-service/target/ticket-service-1.0-SNAPSHOT-boot.jar --server.port=8091
```

Open [Books Swagger UI](http://127.0.0.1:8090/swagger-ui/index.html) or
[Helpdesk Swagger UI](http://127.0.0.1:8091/swagger-ui/index.html).
In Postman select **Import → Files** and choose the Day 33 JSON under postman.
Choose **Day 33 - Spring Data JPA Part 2 → Run collection**. Keep all 20 requests
in order, no environment, no authentication, one iteration, no data file and
50 ms delay. Keep the default collection URLs for these ports. Run requests 01–09
in sequence for the loan demo and 11–20 for the ticket demo. Check that all 20
assertions pass. Export as v2.1 if edited. Equivalent Newman 6 command:

```powershell
newman run 1.daily-tasks/week-1/day-33-spring-data-jpa/postman/day-33.postman_collection.json --iteration-count 1 --delay-request 50
```

## Results and evidence

| Check | Observed result |
| --- | --- |
| Books and Helpdesk test suites | 13 Books and 26 ticket-service tests passed |
| Regression runs from isolated source copies | Day 30 Books passed 7, Day 31 Books passed 8, Day 32 Books passed 10 and Assignment 6 passed 5 |
| Day 15, 16 and 17 console checks | 18, 7 and 16 passed respectively |
| [Hibernate and rollback evidence](evidence/01-jpa-query-rollback-optimistic-locking.png) | Both main lists used two SQL statements including the count for full pages of one and three rows. Both rollback and stale entity checks passed. |
| [Postman Desktop](evidence/02-postman-collection-results.png) and [Newman](evidence/02-newman-run.txt) | 20 of 20 passed in each run against MySQL, including expected 400 and 409 responses |
| [Maven reactor](evidence/03-jfs27-maven-build-success.png) | All five entries succeeded |
| Git evidence | 04-git-commit-push.png |

Query counts come from Hibernate statistics on H2. The MySQL runs verify API
behavior. The stale entity tests simulate two readers and a later conflicting save.
They do not measure load or throughput. Borrowing records the current borrower
only. Returns and loan history are outside this exercise.

Required commit message — `day-33: spring-data-jpa`.
