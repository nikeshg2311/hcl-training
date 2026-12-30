# Day 35 - Project Build Day, Service 1

Week 6 / Sprint 3 / Module 6 / JFS-27 IT Helpdesk

The [ticket service](../../../2.project/JFS-27-IT-Helpdesk/ticket-service) is the first domain service from Days 29-33. This review follows a ticket from HTTP validation through JPA and checks the result in a separate request.

- [Layer review and partner checklist](daily-hands-on/review.md)
- [API contract and transaction walkthrough](project/ticket-service.md)
- [Integration tests](../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/test/java/com/hcl/jfs27/ticket/Day35Tests.java)
- [Build and test results](evidence/build.txt)

## Reproduce

From the repository root with Java 21 and Maven, run the focused tests or the full build.

```powershell
mvn -f 2.project/JFS-27-IT-Helpdesk/ticket-service/pom.xml test "-Dtest=Day35Tests,Day33Tests,OpenApiTests,PaginationTests"
mvn -f 2.project/JFS-27-IT-Helpdesk/pom.xml package
```

The ticket tests use Spring Boot, MockMvc, Flyway and isolated H2 databases in MySQL mode. No running MySQL server is needed for these tests.

The review uses the five areas in the training sheet. The exact wording of Concept Mandate rows 5-6 and a partner review are still needed for final sign-off.
