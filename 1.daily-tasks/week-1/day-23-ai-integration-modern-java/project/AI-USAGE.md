# Day 23 – AI Usage in JFS-27 IT Helpdesk

## Overview

- Project: JFS-27 IT Helpdesk & Service Desk Ticketing
- AI Tool: GitHub Copilot
- Language: Java 21
- Database: MySQL 8.0
- IDE: Visual Studio Code
- Objective: Review, improve and independently validate AI-generated Java Stream pipelines and SQL queries.

## 1. Java Stream Review and Improvement

### Stream 1 – Urgent Unresolved Tickets

**Business requirement:**

Retrieve HIGH and CRITICAL priority tickets whose status is OPEN or IN_PROGRESS for the Team Lead dashboard.

### Original AI-generated pipeline

```java
List<Ticket> urgentUnresolvedTickets = tickets.stream()
        .filter(ticket ->
            ("HIGH".equals(ticket.getPriority()) ||
             "CRITICAL".equals(ticket.getPriority()))
            &&
            ("OPEN".equals(ticket.getStatus()) ||
             "IN_PROGRESS".equals(ticket.getStatus())))
        .sorted(Comparator.comparing(Ticket::getTicketId))
        .toList();
```

### Human review

The original AI-generated pipeline was logically correct. However, it used string-based status comparisons instead of the existing TicketStatus enum introduced in Day 17.

The combined filtering condition could also be separated to improve readability and maintainability.

### Improved pipeline

```java
List<Ticket> improvedResult = tickets.stream()
        .filter(ticket ->
            "HIGH".equals(ticket.getPriority()) ||
            "CRITICAL".equals(ticket.getPriority()))
        .filter(ticket ->
            ticket.getStatusType() == TicketStatus.OPEN ||
            ticket.getStatusType() == TicketStatus.IN_PROGRESS)
        .sorted(Comparator.comparing(Ticket::getTicketId))
        .toList();
```

### Improvements applied

- Replaced string-based status comparisons with enum constants.
- Separated priority and status filtering conditions.
- Reused the existing project model classes.
- Improved type safety, readability and maintainability.
- Preserved the original business logic.

### Validation results

| Test | Expected | Actual | Status |
|---|---|---|---|
| Total input tickets | 10 | 10 | PASS |
| Urgent unresolved tickets | 4 | 4 | PASS |
| Original AI result IDs | 101, 102, 107, 108 | Matched | PASS |
| Improved result IDs | 101, 102, 107, 108 | Matched | PASS |
| Output equivalence | Identical | Identical | PASS |
| Original data validation | Unchanged | Passed | PASS |

**Functional errors identified:** None.

**Improvement type:** Type safety and maintainability.

**Validation approach:** Both pipelines were executed using the actual Ticket, TicketStatus and BaseEntity classes from the existing JFS-27 project with a controlled dataset.

**Limitations:** The original Maven project was not modified. Data preservation was checked using ticket string representations and update timestamps.

**Final status:** PASS

**Technical evidence:** 09-project-stream-1-urgent-ticket-validation.png

**Source files:**

- AI-Project-Stream-1-Original.txt
- UrgentTicketValidation.java

**Learning outcome:** AI-generated code can be functionally correct while still requiring improvements to align with existing project architecture and modern Java practices.

---

### Stream 2 – Active Agent Workload Calculation

**Business requirement:**

Calculate the number of active tickets assigned to each agent for the Team Lead dashboard. Include only OPEN and IN_PROGRESS tickets and exclude unassigned tickets.

### Original AI-generated pipeline

```java
Map<String, Long> activeTicketWorkload = tickets.stream()
        .filter(ticket ->
                "OPEN".equals(ticket.getStatus())
                || "IN_PROGRESS".equals(ticket.getStatus()))
        .filter(ticket ->
                ticket.getAssignedTo() != null
                && !ticket.getAssignedTo().isBlank())
        .collect(Collectors.groupingBy(
                Ticket::getAssignedTo,
                Collectors.counting()
        ));
```

### Issues identified during human review

1. The null check was redundant because the existing Ticket.getAssignedTo() method converts null values into empty strings.
2. String-based status comparisons did not utilize the existing TicketStatus enum.
3. Agent names containing leading or trailing whitespace were treated as separate Map keys.

### Edge-case requirement refinement

Agent names with accidental leading or trailing whitespace should be treated as the same agent.

For example, "Agent1" and " Agent1 " should contribute to the same workload count.

This normalization rule was introduced during human review and was not explicitly specified in the original AI prompt.

### Improved pipeline

```java
Map<String, Long> improvedWorkload = tickets.stream()
        .filter(ticket ->
                ticket.getStatusType() == TicketStatus.OPEN
                || ticket.getStatusType() == TicketStatus.IN_PROGRESS)
        .filter(ticket ->
                !ticket.getAssignedTo().isBlank())
        .collect(Collectors.groupingBy(
                ticket -> ticket.getAssignedTo().strip(),
                Collectors.counting()
        ));
```

### Improvements applied

- Replaced status strings with existing enum constants.
- Removed the redundant null check.
- Used String.strip() to normalize agent names.
- Prevented workload fragmentation caused by surrounding whitespace.
- Preserved the original ticket data.

### Test 1 – Normal dataset

Total input tickets: 12

Expected workload:

- Agent1: 3
- Agent2: 2
- Agent3: 1

Original AI validation: PASS

Improved validation: PASS

### Test 2 – Whitespace edge case

Total input tickets: 6

Expected workload:

- Agent1: 2
- Agent2: 1

Original AI output:

- "Agent1": 1
- " Agent1 ": 1
- "Agent2": 1

Original AI validation: FAIL

Corrected output:

- Agent1: 2
- Agent2: 1

Improved validation: PASS

### Final validation

| Validation | Result |
|---|---|
| Normal dataset | PASS |
| Normalization issue detected | YES |
| Normalization correction | PASS |
| Original data validation | PASS |
| Final result | PASS |

**Improvement type:** Robustness, data normalization, type safety and maintainability.

**Validation approach:** Both pipelines were executed using actual JFS-27 model classes and controlled normal and edge-case datasets.

**Limitations:** Agent name normalization was an additional requirement introduced during review. Production workload calculations should preferably group by unique agent IDs. The original Maven project was not modified.

**Technical evidence:** 10-project-stream-2-agent-workload-validation.png

**Source files:**

- AI-Project-Stream-2-Original.txt
- AgentWorkloadValidation.java

**Learning outcome:** AI-generated code should be validated against both normal datasets and edge cases. Correct results on normal datasets do not guarantee robustness against inconsistent input data.

---


## 2. Project SQL Review and Improvement

### SQL 1 – Support Group Workload Report

**Business requirement:**

Generate a workload report for every support group, including groups without tickets. Display total tickets, individual status counts and active ticket counts.

### Original AI-generated query

```sql
SELECT
    sg.group_id,
    sg.group_name,
    COUNT(t.ticket_id) AS total_tickets,
    COALESCE(SUM(CASE WHEN t.status = 'OPEN' THEN 1 ELSE 0 END), 0) AS open_tickets,
    COALESCE(SUM(CASE WHEN t.status = 'IN_PROGRESS' THEN 1 ELSE 0 END), 0) AS in_progress_tickets,
    COALESCE(SUM(CASE WHEN t.status = 'RESOLVED' THEN 1 ELSE 0 END), 0) AS resolved_tickets,
    COALESCE(SUM(CASE WHEN t.status = 'CLOSED' THEN 1 ELSE 0 END), 0) AS closed_tickets,
    COALESCE(SUM(CASE WHEN t.status IN ('OPEN', 'IN_PROGRESS') THEN 1 ELSE 0 END), 0) AS active_tickets
FROM jfs27_it_helpdesk.support_group AS sg
LEFT JOIN jfs27_it_helpdesk.ticket AS t
    ON t.group_id = sg.group_id
GROUP BY sg.group_id, sg.group_name
ORDER BY active_tickets DESC, sg.group_id ASC;
```

### Human review

The original AI-generated query correctly implemented LEFT JOIN, conditional aggregation, GROUP BY and sorting.

The COUNT(t.ticket_id) expression correctly prevents empty support groups from being counted as having one ticket.

However, the five COALESCE expressions were redundant because the CASE expressions already return zero for unmatched conditions, and LEFT JOIN preserves every support group.

### Improved query

```sql
SELECT
    sg.group_id,
    sg.group_name,
    COUNT(t.ticket_id) AS total_tickets,
    SUM(CASE WHEN t.status = 'OPEN'
        THEN 1 ELSE 0 END) AS open_tickets,
    SUM(CASE WHEN t.status = 'IN_PROGRESS'
        THEN 1 ELSE 0 END) AS in_progress_tickets,
    SUM(CASE WHEN t.status = 'RESOLVED'
        THEN 1 ELSE 0 END) AS resolved_tickets,
    SUM(CASE WHEN t.status = 'CLOSED'
        THEN 1 ELSE 0 END) AS closed_tickets,
    SUM(CASE WHEN t.status IN ('OPEN', 'IN_PROGRESS')
        THEN 1 ELSE 0 END) AS active_tickets
FROM jfs27_it_helpdesk.support_group AS sg
LEFT JOIN jfs27_it_helpdesk.ticket AS t
    ON t.group_id = sg.group_id
GROUP BY sg.group_id, sg.group_name
ORDER BY active_tickets DESC, sg.group_id ASC;
```

### Improvements applied

- Removed five redundant COALESCE expressions.
- Simplified conditional aggregation.
- Preserved LEFT JOIN and correct ticket counting.
- Improved query readability and maintainability.

### Test 1 – Normal dataset

| Metric | Expected | Actual | Result |
|---|---|---|---|
| Report rows | 20 | 20 | PASS |
| Unique groups | 20 | 20 | PASS |
| Total tickets | 40 | 40 | PASS |
| OPEN | 10 | 10 | PASS |
| IN_PROGRESS | 10 | 10 | PASS |
| RESOLVED | 0 | 0 | PASS |
| CLOSED | 20 | 20 | PASS |
| Active tickets | 20 | 20 | PASS |

Both original and improved queries returned identical results.

### Test 2 – Empty support group

A temporary support group was inserted inside a transaction to validate the handling of groups without tickets.

Reported test results:

- Support groups: 21
- Total tickets: 40
- Temporary group ticket counts: 0
- Original query: PASS
- Improved query: PASS

The full edge-case report results were confirmed during manual testing.

### Test 3 – Rollback verification

| Metric | Expected | Actual | Result |
|---|---|---|---|
| Support groups | 20 | 20 | PASS |
| Total tickets | 40 | 40 | PASS |
| Temporary group count | 0 | 0 | PASS |

The temporary record was successfully removed using ROLLBACK.

### Final validation

- Normal dataset validation: PASS
- Empty support group validation: PASS
- Rollback validation: PASS
- Consolidated validation: PASS

**Functional errors identified:** None.

**Improvement type:** Query simplicity and maintainability.

**Limitations:** Validation was performed on a controlled training dataset. No query performance improvement was measured. The temporary record was removed, but the auto-increment sequence may have advanced.

**Source files:**

- AI-Project-SQL-1-Original.sql
- AI-Project-SQL-1-Improved.sql
- Project-SQL-1-Validation.sql

**Technical evidence:**

- 11-project-sql-1-empty-group-validation.png
- 12-project-sql-1-rollback-validation.png
- 13-project-sql-1-consolidated-validation.png

**Learning outcome:** AI-generated SQL must be validated against known row counts, aggregation results and edge cases. LEFT JOIN and COUNT(column) are essential when reporting parent records without matching child records.

---

### SQL 2 – SLA Compliance Report

**Business requirement:**

Generate an SLA compliance report for every support group, displaying total tickets, total SLA events, completed events, pending events, breached events and SLA compliance percentage.

### Original AI-generated query

```sql
WITH ticket_counts AS (
    SELECT
        t.group_id,
        COUNT(t.ticket_id) AS total_tickets
    FROM jfs27_it_helpdesk.ticket AS t
    GROUP BY t.group_id
),
sla_counts AS (
    SELECT
        t.group_id,
        COUNT(e.event_id) AS total_sla_events,
        SUM(CASE WHEN e.occurred_at IS NOT NULL
            THEN 1 ELSE 0 END) AS completed_events,
        SUM(CASE WHEN e.occurred_at IS NULL
            THEN 1 ELSE 0 END) AS pending_events,
        SUM(CASE WHEN e.breached = 1
            THEN 1 ELSE 0 END) AS breached_events,
        SUM(CASE WHEN e.occurred_at IS NOT NULL
            AND e.breached = 0
            THEN 1 ELSE 0 END)
            AS completed_non_breached_events
    FROM jfs27_it_helpdesk.ticket AS t
    JOIN jfs27_it_helpdesk.sla_event AS e
        ON e.ticket_id = t.ticket_id
    GROUP BY t.group_id
)
SELECT
    sg.group_id,
    sg.group_name,
    COALESCE(tc.total_tickets, 0) AS total_tickets,
    COALESCE(sc.total_sla_events, 0) AS total_sla_events,
    COALESCE(sc.completed_events, 0) AS completed_events,
    COALESCE(sc.pending_events, 0) AS pending_events,
    COALESCE(sc.breached_events, 0) AS breached_events,
    CASE
        WHEN COALESCE(sc.completed_events, 0) = 0 THEN NULL
        ELSE ROUND(
            100.0 * sc.completed_non_breached_events
            / sc.completed_events, 2
        )
    END AS sla_compliance_percentage
FROM jfs27_it_helpdesk.support_group AS sg
LEFT JOIN ticket_counts AS tc
    ON tc.group_id = sg.group_id
LEFT JOIN sla_counts AS sc
    ON sc.group_id = sg.group_id
ORDER BY sg.group_id ASC;
```

### Human review

The original AI-generated query correctly used separate Common Table Expressions (CTEs) to prevent duplicate ticket counting when joining tickets with multiple SLA events.

The compliance calculation correctly excluded pending events from the denominator.

The CASE expression used to prevent division by zero was functionally correct. However, it could be simplified using NULLIF() to improve readability and maintainability.

### Improved compliance calculation

The original CASE expression was replaced with:

```sql
ROUND(
    100.0 * sc.completed_non_breached_events
    / NULLIF(sc.completed_events, 0),
    2
) AS sla_compliance_percentage
```

All other query logic was preserved.

### Improvements applied

- Replaced the CASE-based division guard with NULLIF().
- Simplified the SLA compliance calculation.
- Preserved protection against division by zero.
- Preserved separate ticket and SLA event aggregation.
- Retained support groups without matching records.
- Preserved the original business logic.

### Test 1 – Normal dataset

| Metric | Expected | Actual | Result |
|---|---|---|---|
| Report rows | 20 | 20 | PASS |
| Unique support groups | 20 | 20 | PASS |
| Total tickets | 40 | 40 | PASS |
| Total SLA events | 80 | 80 | PASS |
| Completed events | 60 | 60 | PASS |
| Pending events | 20 | 20 | PASS |
| Breached events | 0 | 0 | PASS |
| Minimum compliance | 100.00% | 100.00% | PASS |
| Maximum compliance | 100.00% | 100.00% | PASS |

Both original and improved queries returned identical results.

### Test 2 – Completed SLA breach

SLA event 1 was temporarily marked as breached inside a transaction.

Expected Network Support results:

- Total tickets: 2
- Total SLA events: 4
- Completed events: 3
- Pending events: 1
- Breached events: 1
- Completed non-breached events: 2
- SLA compliance: 66.67%

Calculation:

```text
SLA compliance = (2 / 3) × 100
               = 66.67%
```

Original query: PASS

Improved query: PASS

The temporary modification was successfully rolled back.

### Test 3 – Pending SLA breach

SLA event 65 was temporarily marked as breached while its occurred_at value remained NULL.

Expected Network Support results:

- Completed events: 3
- Pending events: 1
- Breached events: 1
- SLA compliance: 100.00%

A pending breached event contributes to the breach count but does not affect completed-event compliance.

Both queries were executed during manual testing. The temporary modification was rolled back, and the original breach flag was restored.

### Test 4 – Zero completed SLA events

The occurred_at values of SLA events 1, 2 and 64 were temporarily set to NULL inside a transaction.

Expected Network Support results:

- Total tickets: 2
- Total SLA events: 4
- Completed events: 0
- Pending events: 4
- Breached events: 0
- SLA compliance: NULL

The original CASE expression and improved NULLIF() expression were tested against this edge case.

The original timestamps were successfully restored using ROLLBACK.

### Final consolidated validation

| Validation | Result |
|---|---|
| Normal dataset | PASS |
| Completed breach scenario | PASS |
| Rollback verification | PASS |
| Final report row count | PASS |
| Final ticket count | PASS |
| Final SLA event count | PASS |
| Final consolidated validation | PASS |

**Functional errors identified:** None in the verified results.

**Improvement type:** Query simplicity, readability and maintainability.

**Limitations:**

- Validation was performed on a controlled training dataset.
- SLA compliance measures completed events using stored breach flags.
- Pending overdue events are not dynamically evaluated.
- Business-hour SLA calculations were not implemented.
- No query performance improvement was measured.
- The original Java Maven project was not modified.

**Learning outcome:** AI-generated SQL should be independently validated using known-answer datasets, boundary conditions