# Five-minute Swagger demo

Open Swagger UI on the fresh test instance. Use **Try it out**, choose JSON, then **Execute** for each call. Keep the payloads below ready to paste. The example uses IDs 1 and 2. Substitute the actual IDs returned by POST.

| Time | Operations | Show the audience |
| --- | --- | --- |
| 0:00-0:30 | GET /api/tickets/welcome and GET /api/tickets/config | The test profile has a one-hour SLA target and notifications disabled. |
| 0:30-1:20 | POST /api/v1/tickets twice | Create Router, then change the title to Switch. Both return 201 with version 0. |
| 1:20-2:00 | GET /api/v1/tickets and GET /api/v1/tickets/{id} | Filter by OPEN and HIGH with size 2. Read Router and point out the version. |
| 2:00-2:40 | POST and GET /api/v1/tickets/{id}/comments | Add a public comment on Router. Read it back. |
| 2:40-3:10 | PATCH /api/v1/tickets/{id}?version=0 | Move Router to IN_PROGRESS. Its version becomes 1. |
| 3:10-4:30 | POST /api/v1/tickets/batch, GET Router, retry POST | Send the stale batch. Show 409 and reread Router at IN_PROGRESS, version 1. Correct only the Switch version to 0. The retry returns 200 and versions 2 and 1. |
| 4:30-5:00 | GET /api/tickets/summary | One ticket is RESOLVED and one OPEN. Priorities are HIGH and LOW. Both totals reconcile to two tickets. |

## Payloads in presentation order

**Create** twice, changing Router to Switch for the second call.

```json
{"title":"Router","description":"Offline","category":"Network","priority":"HIGH","createdBy":"Sam"}
```

**Comment** on Router.

```json
{"author":"Sam","content":"Power restored"}
```

**Patch** Router.

```json
{"status":"IN_PROGRESS"}
```

**Batch** with a deliberately stale Switch version.

```json
{"changes":[
  {"id":1,"version":1,"update":{"status":"RESOLVED"}},
  {"id":2,"version":1,"update":{"priority":"LOW"}}
]}
```

## Two practice questions

**Why did the entire batch fail when only Switch had a stale version?**

The service runs the batch in one transaction. It flushes the first update to get the new version. The second change raises a conflict before commit, rolling back the first write. The follow-up GET confirms that Router still has version 1.

**How should a client recover from a 409?**

Fetch the current ticket, compare it with the intended edit, and reconcile any conflicting changes. Retry with the current version only after that review. Here Switch was never edited and its version remained 0.
