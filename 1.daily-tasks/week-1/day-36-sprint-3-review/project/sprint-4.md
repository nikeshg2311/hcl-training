# JFS-27 backlog and proposed Sprint 4 plan

**Goal** Allow an authorized team lead to reassign a ticket and verify that concurrent edits cannot overwrite the new assignment.

## Backlog after Sprint 3

| Item | State | Evidence or next step |
| --- | --- | --- |
| Ticket lifecycle, public comments and service overview | Verified in H2 | [Swagger run](../evidence/swagger-results.json) |
| Versioned batch updates and rollback | Verified in H2 | [Conflict](../evidence/conflict.png) and [retry](../evidence/retry.png) |
| Partner review and Concept Mandate rows 5-6 | Carry over | [Day 35 PR](https://github.com/nikeshg2311/hcl-training/pull/10) |
| FR5 team lead reassignment | Proposed for Sprint 4 | The REST response currently returns an empty assignedTo field. |
| FR4 working-hour SLA calculations | Later | Confirm business calendar and holiday rules before estimating. |

## Sprint 4 sequence

| Order | Priority | Work | Acceptance check |
| --- | --- | --- | --- |
| 1 | High | Complete the partner review and confirm the role and agent data contracts. | Record decisions and resolve review findings with regression checks. |
| 2 | High | Establish authenticated identity and team lead authorization before enabling reassignment. | Unauthenticated and unauthorized requests return 401 and 403 respectively and leave the ticket unchanged. |
| 3 | High | Persist an eligible assignee through a versioned service transaction. | A lead can reassign a ticket. A new GET returns the assignee and incremented version. A stale edit returns 409 without overwriting it. |
| 4 | High | Document reassignment and conflict recovery in Swagger. | Demonstrate success, denial, stale edit and deliberate retry using fresh data. |
| 5 | Medium | Verify the versioned workflow on an isolated MySQL schema. | Compare rollback results with the H2 rehearsal and attach test output to the review. |

Start with review and dependencies, implement authorization before writes, then reserve the final review for regression tests and the Swagger walkthrough. If the identity contract is delayed, keep reassignment disabled and complete the database and documentation checks first.
