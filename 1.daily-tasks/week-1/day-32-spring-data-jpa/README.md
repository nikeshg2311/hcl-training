# Day 32 — Spring Data JPA, Part 1

Week 6, Sprint 3, Module 6. The exercise extends the Day 31 Books API and the JFS-27
ticket REST service. The completion check is to restart both Java applications and
retrieve the same records from MySQL. The submission stays under week-1.

## What changed

| Application | Source and deliverable | Learning objective |
| --- | --- | --- |
| Books API | [Application](daily-hands-on/BooksAPI), [repositories](daily-hands-on/BooksAPI/src/main/java/com/hcl/training/booksapi/repository), [V1 migration](daily-hands-on/BooksAPI/src/main/resources/db/migration/V1__books.sql) | Persist books and author IDs, query by title or author, seed sample data once |
| JFS-27 | [Integration notes](project/JPA-INTEGRATION.md), [repositories](../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/repository), [migrations](../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/resources/db/migration) | Keep public tickets, comments and PATCH changes across application restarts |

Java 21, Spring Boot 4.2.0, Spring Data JPA, Hibernate, Maven, Flyway and MySQL 8.0.44
were used. The tests use H2 in MySQL compatibility mode for isolation. The restart
check and HTTP collection ran against MySQL itself.

## How the pieces work

The controller validates a request DTO. A transactional service calls a repository,
then returns a response DTO. The DTO keeps persistence fields out of the public API.

- **Entity mapping.** `@Entity` maps Book to a row. `@Id` identifies the primary key,
  `@GeneratedValue(IDENTITY)` reads the ID allocated by MySQL and `@Column` describes
  column details. The database maintains IDs even after a restart.
- **Repositories.** JpaRepository supplies CRUD methods. Spring translates
  `findByAuthorContainingIgnoreCase` into a substring search. A separate JPQL
  `@Query` looks up an exact author name for the nested author endpoint.
  JPQL uses entity properties. Native SQL in TicketRecordRepository looks up
  the default group and policy using their database tables.
- **Schema generation.** Flyway applies versioned SQL in order and records checksums.
  Hibernate uses `ddl-auto: validate` to check mappings at startup. Using automatic
  create or create-drop on the persistent database could destroy the saved records.
  Flyway clean is disabled. Add a new migration to change an applied schema.

## Run from the repository root

Use JDK 21, Maven and an empty pair of MySQL databases. An administrator can run
[the setup SQL](sql/create-databases.sql) once. Use an account with schema migration
and data access privileges limited to these two databases. Existing coursework
tables in jfs27_it_helpdesk are outside this setup.

PowerShell prompts for credentials without displaying the password. Set the host
and port only when they differ from 127.0.0.1 and 3306. The verification machine
used a private MySQL instance on 3332. Its files and secrets are excluded from Git.

```powershell
$day = '1.daily-tasks/week-1/day-32-spring-data-jpa'
$login = Get-Credential -Message 'Day 32 MySQL account'
$env:DAY32_USER = $login.UserName
$env:DAY32_PASSWORD = $login.GetNetworkCredential().Password
mvn -f "$day/daily-hands-on/BooksAPI/pom.xml" clean package
Push-Location 2.project/JFS-27-IT-Helpdesk
mvn clean package
Pop-Location
python "$day/verify-restart.py"
```

The [restart check](verify-restart.py) requires Python 3 with assertions enabled.
It uses free ports 8090 and 8091, starts both JARs, creates uniquely named records,
updates a ticket and adds a comment. It restarts both JVMs, compares the saved data,
and stops the apps. Test records remain in the dedicated schemas.

For interactive use, run each command in its own terminal with the same environment.
Omit the port overrides for the original defaults of 8080 and 8081.

```powershell
java -jar 1.daily-tasks/week-1/day-32-spring-data-jpa/daily-hands-on/BooksAPI/target/books-api-0.0.1-SNAPSHOT.jar --server.port=8090
java -jar 2.project/JFS-27-IT-Helpdesk/ticket-service/target/ticket-service-1.0-SNAPSHOT-boot.jar --server.port=8091
```

## API and Postman

Open [Books Swagger UI](http://127.0.0.1:8090/swagger-ui/index.html) or
[Helpdesk Swagger UI](http://127.0.0.1:8091/swagger-ui/index.html).

| Method | Path | Purpose |
| --- | --- | --- |
| GET, POST | /api/v1/books | List or create. Try ?author=gosL or ?title=java&author=gosling |
| GET, PUT, PATCH, DELETE | /api/v1/books/{id} | Read, replace, edit or remove a book |
| GET | /api/v1/authors/{id}/books | Find books by the registered author ID |
| GET, POST | /api/v1/tickets | Filter and page tickets or create one |
| GET, PATCH | /api/v1/tickets/{id} | Read a ticket or change its status, priority or description |
| GET, POST | /api/v1/tickets/{id}/comments | Read or add public comments |
| GET | /api/tickets/summary | Check stored counts and the JPA storage label |

In Postman choose **Import → Files** and select the
[collection](postman/day-32.postman_collection.json). Open **Day 32 - Spring Data JPA**.
Leave the environment unset. Collection variables point to 8090 and 8091.
Send **01 Create book** before the author search, and **09 Create ticket** before
ticket requests. Generated IDs are saved automatically. For the full check choose
**Run collection**, all 17 requests in order, one iteration, 50 ms delay, no data file
and no authorization. Review the assertions in the run summary. If edited, export
the collection as v2.1. The initial Desktop import failed. The SDK export was
retested with Newman. Desktop re-import remains unconfirmed.

Equivalent command with Newman 6 installed and both services running:

```powershell
newman run "$day/postman/day-32.postman_collection.json" --iteration-count 1 --delay-request 50
```

The collection removes its own test book and keeps the new ticket and comment.
It checks case-insensitive searches, edits, pagination, invalid input, missing
records and comment ownership. Use only the training databases.

## Verified results

| Check | Result |
| --- | --- |
| Day 32 Books Maven tests | 10 passed, including combined filters and exact author lookup |
| Helpdesk clean package | All modules built. 23 ticket-service tests passed |
| Earlier Books copies and Assignment 6 | Day 30 passed 7, Day 31 passed 8, Assignment 6 passed 5 |
| Console feature tests | Day 15 passed 18, Day 16 passed 7, Day 17 passed 16 |
| MySQL restart | Book 4, ticket 1 in IN_PROGRESS and public comment 1 matched after restart |
| Postman collection via Newman | 17 requests, 17 assertions, zero failures. SDK re-export also passed |

Run the console regressions from the JFS-27 root after packaging.

```powershell
java -cp ticket-service/target/classes app.Day15FeatureTest
java -cp ticket-service/target/classes app.Day16FeatureTest
java -cp ticket-service/target/classes app.Day17FeatureTest
```

## Evidence

1. [MySQL restart verification](evidence/01-mysql-persistence-after-restart.png)
2. [Postman collection results](evidence/02-postman-collection-results.png)
3. [Maven reactor summary](evidence/03-jfs27-maven-build-success.png)
4. Git commit and push evidence — `04-git-commit-push.png`

The project demonstrates durable CRUD, transaction boundaries, derived queries
and versioned schema changes. It does not migrate live employee accounts or old
in-memory records. See the integration notes for identity and assignment limits.

Required Git message — `day-32: spring-data-jpa`.
