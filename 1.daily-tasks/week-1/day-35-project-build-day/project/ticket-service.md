# Ticket service contract

The table covers the ten application operations in TicketRestController and TicketController. The running service publishes Swagger UI at /swagger-ui.html and OpenAPI at /v3/api-docs.

| Method | Path | Expected behavior |
| --- | --- | --- |
| POST | /api/v1/tickets | 201, Location header and a new ticket at version 0 |
| GET | /api/v1/tickets | 200, optional status and priority filters, sorting, pagination and X-Total-Count |
| GET | /api/v1/tickets/{id} | 200 with current version, 404 for a missing positive ID |
| PATCH | /api/v1/tickets/{id}?version=1 | 200 after editing one or more fields, 409 for a stale version |
| POST | /api/v1/tickets/batch | 200 for 1 to 50 valid changes, all committed together |
| POST | /api/v1/tickets/{id}/comments | 201 for a public comment with an author and content |
| GET | /api/v1/tickets/{id}/comments | 200 with public comments in insertion order |
| GET | /api/tickets/welcome | 200 with the service greeting |
| GET | /api/tickets/config | 200 with active ticket settings |
| GET | /api/tickets/summary | 200 with total, status and priority counts |

## Verify rollback in Swagger

1. Create two tickets using the example below. Change the second title to Switch. Record their IDs and versions.

```json
{"title":"Router","description":"Offline","category":"Network","priority":"HIGH","createdBy":"Sam"}
```

2. Replace 1 and 2 with the returned IDs. For two new tickets the second version below is intentionally wrong.

```json
{
  "changes": [
    {"id":1,"version":0,"update":{"status":"IN_PROGRESS"}},
    {"id":2,"version":1,"update":{"priority":"LOW"}}
  ]
}
```

3. POST the batch. Expect 409 with application/problem+json. GET the first ticket again. It should still be OPEN at version 0.
4. Change the second version to 0 and retry. Expect 200, both versions at 1 and the new status and priority visible on subsequent reads.

Spring validates the nested DTOs before calling the service. TicketApiService.updateBatch starts one transaction. Each update flushes managed entities so the response can include the new JPA version. A flush sends SQL while the transaction remains open. A conflict on the second change throws a runtime exception and rolls back the first update too. The entity version also protects against another writer changing a row between lookup and flush.
