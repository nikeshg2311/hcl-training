# Day 35 code review

## Findings resolved in the ticket service

| Area | Finding | Change and verification |
| --- | --- | --- |
| Input validation | A negative version looked like a stale update. A nonpositive ID looked like a missing ticket. | TicketApiService rejects both with 400 before lookup. Day35Tests also checks nested validation at changes[0].update.priority. |
| REST pagination | An offset beyond the JPA integer limit returned a zero count even when matching tickets existed. | TicketRecordRepository counts the filtered rows for this case. PaginationTests expects an empty page and a total of 11 for 11 matching tickets. |
| Persistence | The overview read full ticket entities including descriptions to count statuses and priorities. | A grouped query returns one count per status and priority pair. TicketOverviewService sums these in a read-only transaction. Tests cover an empty database and a populated summary. |
| Swagger | Batch errors omitted the actual problem body. The ticket example omitted the version clients need to edit. | Documented the error schema, version, batch example, ID bounds and count header. Day35Tests reads the generated OpenAPI document. |
| Transactions | Prior rollback coverage called the service directly. | The HTTP test sends a stale second change, reads back the first ticket, then retries and verifies both versions. The test has no surrounding test transaction. |

## Pair review handoff

These are local findings. No partner comments have been received or marked resolved. Use the following checks on both repositories once the partner supplies their link and the original mandate.

- [ ] Record the partner, PR, reviewed commit and exact requirements from rows 5-6.
- [ ] Trace one valid and one invalid request. Check DTO validation, error status and whether an invalid request writes data.
- [ ] Inspect controller dependencies, service transaction boundaries and repository queries. Force the second write to fail and check the first record from a new request.
- [ ] Compare Swagger examples with the actual status codes, headers and response bodies.
- [ ] Link each review thread to a fix and a passing check, then request a second look before resolving it.
