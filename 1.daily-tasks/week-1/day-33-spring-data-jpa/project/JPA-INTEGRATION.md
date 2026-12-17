# JFS-27 — Day 33 integration

The Day 32 REST service already stored ticket and comment rows. This change keeps
its DTOs and filters, adds sorting and makes multiple ticket edits atomic. The
console model and other Maven modules remain unchanged.

## Relationships and fetching

- [TicketRecord](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/entity/TicketRecord.java) owns lazy many-to-one
  references to category and requester. TicketComment owns the ticket foreign
  key. The inverse comments collection uses `mappedBy = "ticket"`.
- TicketRecord also maps the existing ticket_kb_article junction table to
  [KnowledgeArticle](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/entity/KnowledgeArticle.java) with `@ManyToMany`.
  Article content is read-only in this service. The relationship does not cascade
  removal to shared articles. Day 33 does not add KB editing endpoints.
- [TicketRecordRepository](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/repository/TicketRecordRepository.java)
  uses an entity graph for the two references required by the list DTO.
  [TicketCommentRepository](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/repository/TicketCommentRepository.java)
  loads the author with each public comment. Keeping collections out of the
  paged query avoids repeating the same ticket for every comment.
- [ListOptions](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/controller/ListOptions.java) checks field names and
  directions before constructing a Sort and Pageable. SQL applies filtering and
  paging. [TicketRestController](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/controller/TicketRestController.java)
  returns the page content as an array and the total in X-Total-Count. The
  unpaged route remains available. Priority sorting uses stored text order.
  A ticket offset beyond the JPA integer range returns an empty page.

## Transaction and version checks

[V3](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/resources/db/migration/V3__ticket_version.sql) initializes
existing ticket versions to zero. [TicketResponse](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/dto/TicketResponse.java)
returns the version for the next edit. PATCH `/api/v1/tickets/{id}?version=0`
checks a supplied version. It remains optional for older clients. Omitting it
loses the ability to detect an edit that finished before this request began.
Hibernate still detects competing writes after the entity was loaded.

[TicketApiService](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/service/TicketApiService.java) runs updateBatch
through a Spring transaction. The default REQUIRED propagation reuses an
existing transaction or starts one. Each update in the loop runs inside the
outer transaction. Flush sends the SQL and updates the version before mapping
the DTO. A flush does not commit. A later runtime failure rolls the entire
batch back. Checked exceptions would require an explicit rollback rule if
they also needed to trigger rollback.

The [batch DTO](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/dto/TicketBatchRequest.java) requires 1 to 50 changes
with positive IDs, nonnegative versions and validated update objects.
[ApiExceptionHandler](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/main/java/com/hcl/jfs27/ticket/error/ApiExceptionHandler.java) returns HTTP 409
on an optimistic locking failure. A stale request version or a restricted closed
ticket transition also returns 409. Unknown IDs return 404 and invalid inputs
return 400. After a conflict, reload the current record before deciding what to retry.

## Reproduce a failed transaction

Use requests 11–20 in the [collection](../postman/day-33.postman_collection.json).
Create A and B, then set B to IN_PROGRESS using its current version. Try a batch
with both original versions. Substitute the actual IDs for 10 and 11 below.

```http
POST /api/v1/tickets/batch
Content-Type: application/json

{
  "changes": [
    {"id": 10, "version": 0, "update": {"priority": "LOW"}},
    {"id": 11, "version": 0, "update": {"priority": "LOW"}}
  ]
}
```

B now has version 1. The batch returns 409. Reading A again shows HIGH and version
0 even though the service flushed A first. The collection then checks a stale
PATCH and submits both correct versions to demonstrate a successful commit.

## Tests

[Day33Tests](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/test/java/com/hcl/jfs27/ticket/Day33Tests.java) checks
rollback, a detached entity conflict and query counts with different categories
and requesters. Both one-row and three-row full pages executed two statements,
including the count. [PaginationTests](../../../../2.project/JFS-27-IT-Helpdesk/ticket-service/src/test/java/com/hcl/jfs27/ticket/PaginationTests.java)
covers sorted IDs, totals, invalid sorting and compatibility with earlier pagination.
The ticket suite passed 26 tests. The MySQL HTTP run also verified that a stale
second change leaves the first ticket unchanged. See the [run guide](../README.md)
for commands and evidence.
