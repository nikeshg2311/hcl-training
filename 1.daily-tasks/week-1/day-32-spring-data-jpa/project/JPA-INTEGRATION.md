# JFS-27 ticket persistence

## Scope

The Day 31 HTTP contract accepts text for requester, category and comment author. The
Day 19 relational model requires foreign keys. Day 32 resolves those names inside
a service transaction before saving the ticket. The existing console menu and
Day 15?17 feature tests keep their original Java model and collection classes.

[Ticket service source](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket)
and [Flyway migrations](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/resources/db/migration).

## Request lifecycle

1. TicketRestController binds JSON or XML to the existing request records.
   Bean Validation and ApiExceptionHandler continue to return field errors.
2. TicketApiService resolves the category, inactive requester, Service Desk group
   and Standard policy. The last two are defaults because the API has no fields for them.
3. TicketRecord maps to ticket. Its requester and category are many-to-one
   associations. MySQL assigns the ID through AUTO_INCREMENT. Computing the
   maximum ID in Java would allow two writers to choose the same number.
4. TicketRecordRepository.search applies optional status and priority filters in JPQL.
   Results use ascending ticket ID for stable ordering. PageRequest pushes the offset
   and limit into the database. With neither parameter supplied, results remain unpaged.
5. PATCH changes a managed entity inside a transaction. Hibernate detects edits on
   commit. Closing saves the timestamp, and reopening checks the three-day window.
6. TicketComment connects a ticket to an author. The derived query filters out
   internal notes in the database. The response DTO includes only public fields.
7. TicketOverviewService reads the same database for summary counts. The reported
   storage type changes from IN_MEMORY to JPA.

## Schema decisions

V1 adapts the 12-table Day 19 design for an empty, dedicated schema. It keeps
the keys, checks and links, widens ticket titles to 255 and user names to 150,
and stores fractional seconds for closure and comment timestamps.
V2 adds the Day 21 checks and indexes and two lookup defaults. Flyway stores
the applied versions in flyway_schema_history. Hibernate validates the mapped
columns during startup. Existing coursework databases are left intact.

A display name produces a deterministic reserved @api.invalid contact address.
These contacts are inactive with no usable password. Matching names share a
contact. Authentication and real employee identity resolution remain future work.
The REST service creates unassigned tickets. Console-only assignments and SLA
timers are separate from the REST data. No old in-memory records are imported.
Use a new migration for future changes once a script has been applied.

## Files and verification

- The module POM adds JPA, Flyway, MySQL, test-only H2 and a runnable boot JAR.
  application.yaml reads credentials from the environment. Test properties select H2.
- TicketApiService and TicketOverviewService use the new repositories. The REST
  controller retains the local page and size parameters. TicketController and
  TicketServiceApplication describe the new storage in the OpenAPI output.
- The entity package adds TicketRecord, TicketComment, Category and Requester.
  The repository package provides one JpaRepository per entity. Flyway runs V1
  and V2 before Hibernate validates these mappings.
- The existing dev profile summary assertion now checks JPA. PaginationTests covers
  filtered pages and bad parameters. TicketPersistenceTests checks internal comment
  exclusion and the three-day reopening rule. The full Maven run passed 23 ticket
  tests. The earlier console tests passed 41 checks.
- Both REST services retain Day 30 validation and Day 31 OpenAPI support.
  Assignment 6 demonstrated the repository pattern with a temporary H2 database.
  Here MySQL stores the data after the process exits. The live restart check
  retrieved the same ticket, status and comment after launching a second JVM.

Invalid DTOs and page bounds return 400. A missing ticket returns 404. A forbidden
reopening returns 409. The test collection and execution steps are in the
[Day 32 README](../README.md).
