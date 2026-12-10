# Day 23 – AI Integration (Modern Java + SQL)

## 1. Overview

- **Week:** 4
- **Sprint:** 2
- **Modules:** 2 and 5
- **Topic:** AI Integration with Modern Java and SQL
- **Project:** JFS-27 IT Helpdesk & Service Desk Ticketing

The objective of this exercise is to generate Java Stream pipelines and SQL queries using GitHub Copilot, independently validate their correctness, identify potential issues and improve the generated implementations through human review.

## 2. Technologies Used

- Java 21
- Java Stream API
- GitHub Copilot
- MySQL 8.0
- MySQL Workbench
- Visual Studio Code
- Git and GitHub

## 3. Concepts Covered

### Modern Java

- Stream pipelines
- Filtering and sorting
- Collectors
- Grouping and aggregation
- Enum-based comparisons
- String normalization
- Side-effect validation
- Edge-case testing

### SQL

- INNER JOIN and LEFT JOIN
- GROUP BY and HAVING
- Conditional aggregation
- Common Table Expressions (CTEs)
- COUNT and DISTINCT
- COALESCE and NULLIF
- Division-by-zero handling
- Transaction-based validation
- ROLLBACK

## 4. Daily Hands-on Tasks

### Java Stream Pipelines

A controlled dataset containing 10 student records was used to independently validate three AI-generated Stream pipelines.

| Pipeline | Expected Result | Status |
|---|---|---|
| Filter eligible students | 8 students | PASS |
| Department-wise average marks | 3 departments | PASS |
| Top three students | IDs 102, 108, 101 | PASS |

Additional checks included output ordering, tie-breaking and preservation of the original input data.

### SQL Reports

The existing Day 20 e-commerce database was used to validate three AI-generated SQL reports.

| Report | Expected Result | Status |
|---|---|---|
| Customers without orders | 2 customers | PASS |
| Category-wise completed sales | 5 categories | PASS |
| Categories with average order value above 3000 | 3 categories | PASS |

The category-wise sales report was independently verified against a total completed revenue of 138000 and a total quantity of 36.

## 5. Project-Specific Tasks

### Project Java Stream 1 – Urgent Unresolved Tickets

Retrieve HIGH and CRITICAL priority tickets whose status is OPEN or IN_PROGRESS.

Improvements:

- Replaced string-based status comparisons with TicketStatus enum constants.
- Separated filtering conditions for better readability.
- Reused existing JFS-27 model classes.

Expected ticket IDs: 101, 102, 107, 108.

Final validation: PASS.

### Project Java Stream 2 – Active Agent Workload

Calculate active ticket counts for each assigned agent.

Improvements:

- Reused TicketStatus enum constants.
- Removed redundant null checking.
- Normalized agent names using String.strip().
- Prevented workload fragmentation caused by surrounding whitespace.

The original pipeline failed the additional whitespace normalization requirement. The improved pipeline passed both normal and edge-case datasets.

Final validation: PASS.

### Project SQL 1 – Support Group Workload Report

Generate a workload report for every support group, including groups without tickets.

Improvements:

- Removed redundant COALESCE expressions.
- Simplified conditional aggregation.
- Preserved LEFT JOIN and accurate ticket counting.

| Metric | Validated Result |
|---|---:|
| Support groups | 20 |
| Total tickets | 40 |
| Open tickets | 10 |
| In-progress tickets | 10 |
| Resolved tickets | 0 |
| Closed tickets | 20 |
| Active tickets | 20 |

Final consolidated validation: PASS.

### Project SQL 2 – SLA Compliance Report

Generate group-wise SLA event counts and completed-event compliance percentages.

Improvements:

- Replaced the CASE-based division guard with NULLIF().
- Preserved separate ticket and SLA event aggregation.
- Retained division-by-zero protection.

| Metric | Validated Result |
|---|---:|
| Support groups | 20 |
| Total tickets | 40 |
| Total SLA events | 80 |
| Completed events | 60 |
| Pending events | 20 |
| Breached events | 0 |
| Baseline compliance | 100.00% |

Additional test scenarios:

- Completed SLA breach.
- Pending SLA breach.
- Zero completed SLA events.
- Transaction rollback and restoration.

Final consolidated validation: PASS.

## 6. AI Validation Methodology

1. Define the business requirement.
2. Generate an implementation using GitHub Copilot.
3. Preserve the original AI-generated implementation.
4. Review the generated logic manually.
5. Identify functional issues or improvement opportunities.
6. Calculate expected results independently.
7. Execute the original and improved implementations.
8. Compare actual results against expected results.
9. Test additional edge cases.
10. Document findings and capture technical evidence.

## 7. AI Review Summary

| Implementation | Human Review Improvement |
|---|---|
| Java Stream 1 | Type safety and readability |
| Java Stream 2 | Data normalization and robustness |
| SQL Report 1 | Removal of redundant expressions |
| SQL Report 2 | Simplified division-by-zero protection |

The original implementations were not automatically assumed to be incorrect. Functional issues, additional requirements and maintainability improvements were documented separately.

## 8. Folder Structure

```text
day-23-ai-integration-modern-java/
├── daily-hands-on/
│   ├── java/
│   └── sql/
├── project/
│   ├── java/
│   ├── sql/
│   └── AI-USAGE.md
├── validation/
│   └── AI-VALIDATION-LOG.md
├── evidence/
└── README.md
```

## 9. Deliverables

- Three AI-generated Java Stream pipelines