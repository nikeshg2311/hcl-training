# Sprint 3 retrospective

## What went well

- All ten documented operations returned successful responses through Swagger UI. The list, detail, comments and summary showed the same ticket lifecycle.
- The deliberate conflict made rollback observable. Router stayed at version 1 after the failed batch and advanced to version 2 after the retry.
- The isolated H2 database allowed a clean restart between rehearsals without changing development data.

## What to improve

| Observation | Next action | Success measure |
| --- | --- | --- |
| Swagger retained edit mode between the two creates. | Keep the browser check for an already editable form. | Two tickets created in one uninterrupted run. Verified in this rehearsal. |
| A stale update requires a separate lookup to see current state. | Add a recovery example to the API documentation. | A reviewer can recover from a 409 without guessing a version. |
| H2 exercises the flow but does not establish MySQL parity. | Repeat the rollback check on an isolated MySQL schema. | Record before and after versions on both databases. |
| Day 35 peer feedback was outstanding at handoff. | Review PR #10 with a partner against the original mandate. | Link feedback, fixes and reviewer confirmation. |
