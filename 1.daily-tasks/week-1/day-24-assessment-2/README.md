# Day 24 – Assessment 2: SQL Checkpoint

## 1. Training Overview

| Parameter | Details |
|---|---|
| Week | 4 |
| Sprint | 2 |
| Module | 5 |
| Day | 24 |
| Topic | Assessment 2 – SQL Checkpoint |
| Assessment Duration | 2.5 hours |
| Maximum Marks | 100 |
| Project | JFS-27 – IT Helpdesk & Service Desk Ticketing System |

## 2. Objective

The objective of this checkpoint is to evaluate the understanding and practical application of relational database concepts, SQL queries, normalization, joins, aggregation, constraints and transaction management.

## 3. Assessment Completion

Assessment 2 was conducted separately through two SQL-based practical questions. Both questions were implemented, tested, documented and submitted to the GitHub repository.

### Question 1 – Student Performance Analytics

The implementation focuses on managing student performance records and generating analytical reports using SQL.

**Submission:** [Assessment 2 – Question 1](../../../assessment/assessment-2/question-1)

**Implementation commit:** `f9c9733`

**Evidence commit:** `1e211f3`

### Question 2 – Online Course Enrollment Analytics

The implementation focuses on managing students, courses, enrollments and payment records using a relational database.

The database contains:

| Entity | Record Count |
|---|---:|
| Student | 10 |
| Course | 5 |
| Enrollment | 15 |
| Payment | 15 |
| Total | 45 |

The implementation includes:

- Relational database schema creation.
- Sample data insertion.
- CRUD operations.
- INNER JOIN and LEFT JOIN queries.
- Course-wise enrollment analytics.
- Incomplete payment analysis.
- Views and indexes.
- Transaction management using COMMIT and ROLLBACK.
- Constraint testing.
- Referential integrity and final database validation.

**Submission:** [Assessment 2 – Question 2](../../../assessment/assessment-2/question-2)

**Implementation commit:** `8fa9ceb`

**Evidence commit:** `11dce7a`

## 4. SQL Concepts Covered

| Concept | Learning Outcome |
|---|---|
| Normalization | Reduce redundancy and prevent data anomalies |
| Primary Key | Uniquely identify records |
| Foreign Key | Maintain referential integrity |
| CRUD Operations | Create, retrieve, update and delete records |
| Joins | Retrieve related information from multiple tables |
| Aggregation | Generate summarized analytical reports |
| GROUP BY | Organize records into groups |
| HAVING | Filter aggregated results |
| Views | Simplify and reuse complex SQL queries |
| Indexes | Support efficient data retrieval |
| Constraints | Prevent invalid database operations |
| Transactions | Manage related database operations reliably |
| COMMIT | Permanently save transaction changes |
| ROLLBACK | Reverse uncommitted transaction changes |

## 5. ACID Properties

- **Atomicity:** Ensures that transaction operations are completed together or rolled back together.
- **Consistency:** Ensures that transactions preserve database integrity and applicable rules.
- **Isolation:** Controls interactions between concurrently executing transactions.
- **Durability:** Ensures that committed changes survive failures under durable database configuration.

Commit, rollback and constraint enforcement were demonstrated through practical SQL exercises. Isolation and durability were also studied as fundamental transaction properties.

## 6. Application to Own Project – JFS-27

**Project Title:** IT Helpdesk & Service Desk Ticketing System

**Database:** `jfs27_it_helpdesk`

The project database was developed progressively during the previous daily training sessions.

### Database Summary

| Parameter | Count |
|---|---:|
| Relational Tables | 12 |
| Sample Records | 402 |
| Primary Key Constraints | 12 |
| Foreign Key Constraints | 15 |
| Unique Constraints | 5 |
| Check Constraints | 17 |
| Total Constraints | 49 |

### Project Database Entities

1. app_user
2. category
3. support_group
4. sla_policy
5. support_group_member
6. ticket
7. assignment
8. comment
9. sla_event
10. kb_article
11. ticket_kb_article
12. csat

### Previous Project Implementations

| Day | Topic | Reference |
|---|---|---|
| Day 18 | Relational Database Concepts and Normalization | [Day 18](../day-18-relational-database-concepts) |
| Day 19 | SQL CRUD Operations | [Day 19](../day-19-crud-operations) |
| Day 20 | Joins and Aggregations | [Day 20](../day-20-joins-aggregations) |
| Day 21 | Views, Indexing and Constraints | [Day 21](../day-21-views-indexing-constraints) |
| Day 22 | Transactions | [Day 22](../day-22-transactions) |
| Day 23 | AI Integration – Modern Java and SQL | [Day 23](../day-23-ai-integration-modern-java) |

**Project Repository:** [JFS-27 IT Helpdesk](../../../2.project/JFS-27-IT-Helpdesk)

## 7. Project SQL Deliverable References

The existing project SQL implementations are available in the following files:

- [Database Schema](../day-19-crud-operations/project/schema.sql)
- [Sample Data](../day-19-crud-operations/project/seed.sql)
- [CRUD Queries](../day-19-crud-operations/project/queries.sql)
- [Analytical Reports](../day-20-joins-aggregations/project/project-reports.sql)
- [Database Views](../day-21-views-indexing-constraints/project/project-views.sql)
- [Database Indexes](../day-21-views-indexing-constraints/project/project-indexes.sql)
- [Database Constraints](../day-21-views-indexing-constraints/project/project-constraints.sql)
- [Constraint Tests](../day-21-views-indexing-constraints/project/project-constraint-tests.sql)
- [Project Transactions](../day-22-transactions/project/project-transactions.sql)

These references collectively represent the project database implementation developed during the SQL training sessions.

## 8. Validation and Technical Evidence

Both Assessment 2 submissions contain their respective SQL scripts, query outputs, validation results, documentation and Git submission evidence.

The existing evidence is retained in the original assessment directories to avoid unnecessary duplication.

- [Question 1 Technical Evidence](../../../assessment/assessment-2/question-1/evidence)
- [Question 2 Technical Evidence](../../../assessment/assessment-2/question-2/evidence)

## 9. Checkpoint Scope

The training schedule describes an SQL checkpoint using the assigned project schema and ten trainer-provided business questions.

However, the actual Assessment 2 was conducted through two separately assigned SQL practical questions. Both questions were completed and submitted.

No additional set of ten project-specific business questions was assigned separately.

Therefore, this Day 24 directory serves as a consolidated documentation and reference point for the completed assessment and previous project SQL implementations.

Existing SQL scripts and technical evidence have not been duplicated or modified.

## 10. Learning Outcomes

Through Assessment 2 and the preceding SQL training sessions, the following practical skills were developed:

- Designing normalized relational database schemas.
- Establishing relationships using primary and foreign keys.
- Writing SQL queries for business requirements.
- Generating analytical reports using joins and aggregation.
- Creating reusable views.
- Understanding indexes and query execution plans.
- Enforcing database integrity through constraints.
- Managing transactions using COMMIT and ROLLBACK.
- Understanding ACID properties.
- Validating database operations through positive and negative testing.
- Maintaining technical documentation and evidence using Git and GitHub.

## 11. Completion Status

| Task | Status |
|---|---|
| Assessment 2 – Question 1 | Completed |
| Assessment 2 – Question 2 | Completed |
| SQL Concepts and Practical Exercises | Completed |
| Project Database Implementation | Completed during previous training sessions |
| Assessment SQL Scripts | Submitted |
| Assessment Technical Evidence | Submitted |
| Assessment GitHub Submission | Completed |
| Formal Assessment Grading | Trainer evaluation |

## 12. Git Commit

`day-24: assessment-2`

## 13. Conclusion

Assessment 2 marks the completion of the SQL assessment checkpoint. Both assigned practical questions were successfully implemented, validated and submitted.

The knowledge gained through this assessment complements the relational database implementation of the JFS-27 IT Helpdesk project and provides a foundation for subsequent Java Full Stack training modules.

This document consolidates the completed assessment work without duplicating existing implementations.