# Assignment 5 – SQL and Database

## Course Enrollment Management System

### 1. Objective

The objective of this assignment is to design and implement a normalized relational database for managing students, courses and enrollments using MySQL.

The assignment demonstrates database design, SQL filtering, joins, aggregate functions, constraints and transaction management.

### 2. Technologies Used

- MySQL 8.0
- MySQL Workbench
- SQL
- Visual Studio Code
- Git and GitHub

### 3. Database Overview

Database name: `assignment5_course_db`

| Table | Description | Records |
|---|---|---:|
| student | Stores student information | 10 |
| course | Stores course information | 5 |
| enrollment | Stores student-course enrollments and marks | 15 |
| Total | | 30 |

### 4. Database Design

The database consists of three normalized tables:

- **Student:** Stores student ID, name, department, email and admission date.
- **Course:** Stores course ID, name, category, fee and duration.
- **Enrollment:** Stores enrollment ID, student ID, course ID, enrollment date and marks.

The Enrollment table resolves the many-to-many relationship between students and courses.

The database is designed up to Third Normal Form (3NF) under the documented business rules.

### 5. Entity Relationship Diagram

![Course Enrollment ER Diagram](design/course-enrollment-schema.png)

Relationships:

- Student to Enrollment – One-to-Many
- Course to Enrollment – One-to-Many

The editable MySQL Workbench model is available in `design/course-enrollment-schema.mwb`.

### 6. Database Constraints

| Constraint | Count |
|---|---:|
| PRIMARY KEY | 3 |
| FOREIGN KEY | 2 |
| UNIQUE | 2 |
| CHECK | 3 |
| Total | 10 |

These constraints support data integrity, prevent duplicate records and maintain valid relationships between tables.

### 7. SQL Operations Implemented

#### SELECT and Filtering

- WHERE
- IN
- BETWEEN
- LIKE
- ORDER BY

| Query | Expected Rows | Actual Rows | Status |
|---|---:|---:|---|
| IT students | 4 | 4 | PASS |
| IT and CSE students | 7 | 7 | PASS |
| Course fee range | 4 | 4 | PASS |
| Student names starting with A | 3 | 3 | PASS |
| Programming courses | 2 | 2 | PASS |
| Marks between 80 and 90 | 7 | 7 | PASS |

#### JOIN Operations

INNER JOIN retrieves matching student and course enrollment records.

LEFT JOIN retrieves all students, including students without enrollments.

| Query | Expected Rows | Actual Rows | Status |
|---|---:|---:|---|
| INNER JOIN | 15 | 15 | PASS |
| LEFT JOIN | 17 | 17 | PASS |
| Students without enrollments | 2 | 2 | PASS |

#### Aggregate Functions

The course reports demonstrate:

- COUNT()
- AVG()
- ROUND()
- GROUP BY
- HAVING
- ORDER BY

### 8. Course-wise Report

| Course | Total Enrollments | Average Marks |
|---|---:|---:|
| Java Programming | 5 | 87.60 |
| SQL and Database | 4 | 84.50 |
| Python Programming | 2 | 73.50 |
| Web Development | 2 | 81.50 |
| Machine Learning | 2 | 88.00 |
| Total | 15 | — |

The aggregate report successfully validates the expected course count, enrollment count and marks range.

### 9. Transaction Management

Transaction management is demonstrated using enrollment ID 1001.

| Operation | Marks | Status |
|---|---:|---|
| Initial value | 85 | Verified |
| Update and COMMIT | 95 | PASS |
| Temporary update | 40 | Executed |
| ROLLBACK | 95 | PASS |
| Restore original value | 85 | PASS |

The original marks and expected record counts were restored after testing.

The demonstration verifies COMMIT and ROLLBACK behavior without leaving temporary changes in the sample dataset.

### 10. Final Database Validation

| Validation | Result | Status |
|---|---:|---|
| Total students | 10 | PASS |
| Total courses | 5 | PASS |
| Total enrollments | 15 | PASS |
| Students without enrollments | 2 | PASS |
| Orphan student references | 0 | PASS |
| Orphan course references | 0 | PASS |
| Duplicate emails | 0 | PASS |
| Duplicate enrollments | 0 | PASS |
| Invalid marks | 0 | PASS |
| Invalid course fees | 0 | PASS |
| Restored marks | 85.00 | PASS |

**Final Database Validation: PASS**

### 11. Project Structure

```
assignment-5/
├── README.md
├── design/
│   ├── course-enrollment-schema.mwb
│   └── course-enrollment-schema.png
├── documentation/
│   ├── normalization.md
│   └── transaction-behavior.md
├── evidence/
│   └── Technical evidence screenshots
└── sql/
    ├── 01-schema.sql
    ├── 02-seed.sql
    ├── 03-select-queries.sql
    ├── 04-join-queries.sql
    ├── 05-course-reports.sql
    ├── 06-transactions.sql
    └── 07-validation.sql
```

### 12. Execution Procedure

1. Open MySQL Workbench.
2. Connect to the local MySQL Server.
3. Open the SQL scripts from the `sql` directory.
4. Execute the scripts in the following order:

| Order | File | Purpose |
|---:|---|---|
| 1 | 01-schema.sql | Create database, tables and constraints |
| 2 | 02-seed.sql | Insert sample records |
| 3 | 03-select-queries.sql | Execute filtering queries |
| 4 | 04-join-queries.sql | Execute INNER JOIN and LEFT JOIN |
| 5 | 05-course-reports.sql | Generate aggregate reports |
| 6 | 06-transactions.sql | Demonstrate COMMIT and ROLLBACK |
| 7 | 07-validation.sql | Validate database integrity |

Use a fresh assignment database when reproducing the exercise. Review the schema and seed scripts before rerunning them against an existing database.

### 13. Technical Evidence

The `evidence` directory contains screenshots demonstrating:

- Database and table creation
- Sample data insertion
- SELECT and filtering operations
- INNER JOIN and LEFT JOIN
- Query validation
- Course-wise aggregate reports
- HAVING clause
- COMMIT and ROLLBACK
- Database constraints
- Referential integrity
- Data quality validation
- Final database validation
- Entity Relationship Diagram

### 14. Documentation

- [Database Normalization](documentation/normalization.md)
- [Transaction Behavior](documentation/transaction-behavior.md)

### 15. Learning Outcomes

- Designing normalized relational databases.
- Implementing primary and foreign keys.
- Applying UNIQUE and CHECK constraints.
- Retrieving data using SQL filtering operations.
- Understanding INNER JOIN and LEFT JOIN.
- Generating reports using aggregate functions.
- Understanding GROUP BY and HAVING.
- Managing transactions using COMMIT and ROLLBACK.
- Validating database consistency and referential integrity.
- Creating ER diagrams using MySQL Workbench.

### 16. Conclusion

The Course Enrollment Management System successfully demonstrates fundamental relational database concepts and SQL operations.

The executed validation queries confirm the expected record counts, query results, transaction behavior and data integrity checks.

**Assignment:** 5 – SQL and Database

**Database Validation Status:** PASS