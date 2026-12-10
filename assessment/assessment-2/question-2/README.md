# Assessment 2 – Question 2

## Online Course Enrollment and Analytics Management System

**Assessment:** Assessment 2  
**Question:** 2 – SQL Database Application Development  
**Maximum Marks:** 50  
**Technology:** MySQL 8.0  
**Tools:** MySQL Workbench, Visual Studio Code, Git and GitHub

## 1. Project Overview

The Online Course Enrollment and Analytics Management System is a relational database application designed to manage student registrations, course information, enrollment records and payment transactions.

The system demonstrates SQL database design, CRUD operations, joins, subqueries, aggregate functions, views, indexing, constraints and transaction management using ACID principles.

## 2. Objectives

- Design a structured relational database.
- Maintain data accuracy using database constraints.
- Perform student registration and CRUD operations.
- Generate course enrollment and payment analytics.
- Identify students with outstanding payments.
- Support efficient enrollment searches using indexing.
- Demonstrate transaction management using COMMIT and ROLLBACK.

## 3. Database Design

Database name: `assessment2_course_enrollment_db`

| Table | Purpose | Records |
|---|---|---:|
| student | Stores student registration details | 10 |
| course | Stores course information and fees | 5 |
| enrollment | Maintains student-course enrollment records | 15 |
| payment | Stores enrollment payment information | 15 |
| Total | | 45 |

### Table Relationships

- Student to Enrollment: One-to-Many.
- Course to Enrollment: One-to-Many.
- Enrollment to Payment: One-to-Many.
- Student and Course have a Many-to-Many

# Assessment 2 – Question 2

## Online Course Enrollment and Analytics Management System

**Assessment:** Assessment 2  
**Question:** 2 – SQL Database Application Development  
**Maximum Marks:** 50  
**Technology:** MySQL 8.0  
**Tools:** MySQL Workbench, Visual Studio Code, Git and GitHub

## 1. Project Overview

The Online Course Enrollment and Analytics Management System is a relational database application designed to manage student registrations, course information, enrollment records and payment transactions.

The system demonstrates SQL database design, CRUD operations, joins, subqueries, aggregate functions, views, indexing, constraints and transaction management using ACID principles.

## 2. Objectives

- Design a structured relational database.
- Maintain data accuracy using database constraints.
- Perform student registration and CRUD operations.
- Generate course enrollment and payment analytics.
- Identify students with outstanding payments.
- Support efficient enrollment searches using indexing.
- Demonstrate transaction management using COMMIT and ROLLBACK.

## 3. Database Design

Database name: `assessment2_course_enrollment_db`

| Table | Purpose | Records |
|---|---|---:|
| student | Stores student registration details | 10 |
| course | Stores course information and fees | 5 |
| enrollment | Maintains student-course enrollment records | 15 |
| payment | Stores enrollment payment information | 15 |
| Total | | 45 |

### Table Relationships

- Student to Enrollment: One-to-Many.
- Course to Enrollment: One-to-Many.
- Enrollment to Payment: One-to-Many.
- Student and Course have a Many-to-Many relationship implemented through the Enrollment table.

## 4. Database Constraints

The database contains 22 constraints.

| Constraint Type | Count |
|---|---:|
| PRIMARY KEY | 4 |
| FOREIGN KEY | 3 |
| UNIQUE | 2 |
| CHECK | 13 |
| Total | 22 |

Primary keys uniquely identify records. Foreign keys maintain referential integrity. UNIQUE constraints prevent duplicate email addresses and duplicate student-course enrollment combinations. CHECK constraints enforce valid data values.

## 5. Project Structure

```text
question-2/
├── README.md
├── evidence/
└── sql/
    ├── 01-schema.sql
    ├── 02-seed.sql
    ├── 03-crud-operations.sql
    ├── 04-analytics-queries.sql
    ├── 05-views-indexes.sql
    ├── 06-transactions.sql
    ├── 07-validation.sql
    └── 08-constraint-tests.sql
```

## 6. Requirements Implementation

| Task | Requirement | Implementation |
|---|---|---|
| 1 | Create four tables with constraints | 01-schema.sql |
| 2 | Insert sample records | 02-seed.sql |
| 3 | Filter students by department using WHERE | 04-analytics-queries.sql |
| 4 | Filter course fees using BETWEEN | 04-analytics-queries.sql |
| 5 | Identify students enrolled in multiple courses using INNER JOIN | 04-analytics-queries.sql |
| 6 | Display all students using LEFT JOIN | 04-analytics-queries.sql |
| 7 | Course-wise enrollment report using GROUP BY and COUNT | 04-analytics-queries.sql |
| 8 | Courses with more than three enrollments using HAVING | 04-analytics-queries.sql |
| 9 | Calculate successful payment revenue using SUM | 04-analytics-queries.sql |
| 10 | Create student enrollment and payment VIEW | 05-views-indexes.sql |
| 11 | Create enrollment search INDEX | 05-views-indexes.sql |
| 12 | Demonstrate COMMIT and ROLLBACK | 06-transactions.sql |
| 13 | Identify students with incomplete payments | 04-analytics-queries.sql |

## 7. CRUD Operations

The following operations were demonstrated using a temporary student record with student ID 111.

- CREATE: Inserted a new student.
- READ: Retrieved the inserted student.
- UPDATE: Modified the department and email address.
- DELETE: Removed the temporary student.

Final validation confirmed that the original student count remained 10 and the temporary student record was removed.

## 8. SQL Analytics Results

### Students Enrolled in Multiple Courses

| Student | Department | Total Courses |
|---|---|---:|
| Kavya | CSE | 3 |
| Sneha | IT | 3 |
| Arun | IT | 2 |
| Priya | CSE | 2 |
| Divya | IT | 2 |

Five students were identified as being enrolled in multiple courses.

### Course-wise Enrollment Report

| Course | Total Enrollments |
|---|---:|
| Java Full Stack | 5 |
| SQL and Database Management | 4 |
| Python Programming | 2 |
| Artificial Intelligence | 2 |
| Web Development | 2 |
| Total | 15 |

### Courses Having More Than Three Enrollments

| Course | Enrollments |
|---|---:|
| Java Full Stack | 5 |
| SQL and Database Management | 4 |

### Payment Revenue Report

- Total payment records: 15
- Successful payments: 11
- Total successful payment revenue: INR 144,000.00

### Outstanding Payment Report

| Student | Course | Outstanding Amount (INR) |
|---|---|---:|
| Priya | Artificial Intelligence | 25,000 |
| Ajay | Python Programming | 5,000 |
| Kavya | SQL and Database Management | 8,000 |
| Sneha | Artificial Intelligence | 25,000 |
| Total | | 63,000 |

Four students were identified as having outstanding course payments.

### Unenrolled Students

The LEFT JOIN report includes all registered students, including two students without enrollment records.

## 9. Views and Indexing

### Database View

A view was created to simplify access to student enrollment and payment information.

The view displays:

- Student name
- Course name
- Enrollment date
- Payment status

### Composite Index

Index name: `idx_enrollment_student_status_date`

Indexed columns:

1. student_id
2. status
3. enrollment_date

The composite index supports enrollment searches involving student ID, enrollment status and enrollment date.

The EXPLAIN execution plan confirmed that MySQL selected the newly created index using range access, with an estimated three rows.

This verifies index utilization. Actual performance improvement on large datasets was not benchmarked.

## 10. Transaction Management

### Successful Transaction – COMMIT

A temporary enrollment and corresponding successful payment were created within a transaction.

- Enrollment ID: 1016
- Student: Manoj
- Course: Java Full Stack
- Payment amount: INR 15,000
- Payment status: SUCCESS

COMMIT successfully saved the enrollment and payment records. The committed records were verified and subsequently removed through a separate cleanup transaction.

### Cancelled Transaction – ROLLBACK

A temporary enrollment and payment operation was demonstrated using ROLLBACK.

Final verification confirmed:

- Rolled-back enrollment count: 0
- Rolled-back payment count: 0
- Rollback validation: PASS

### ACID Properties

- **Atomicity:** Related enrollment and payment operations can be treated as a single transaction.
- **Consistency:** Database constraints maintain valid relationships and data values.
- **Isolation:** Transaction isolation controls interference between concurrent transactions.
- **Durability:** Committed changes are intended to persist after successful transaction completion.

COMMIT and ROLLBACK were demonstrated directly. Concurrent isolation and crash-recovery behavior were not separately tested.

## 11. Negative Constraint Testing

Invalid operations were intentionally executed to verify constraint enforcement.

| Test | Expected Error | Actual Error | Result |
|---|---:|---:|---|
| Duplicate student email | 1062 | 1062 | PASS |
| Enrollment for nonexistent student | 1452 | 1452 | PASS |
| Negative course fee | 3819 | 3819 | PASS |

ROLLBACK was executed after each completed test scenario.

The expected errors demonstrate that MySQL rejected invalid operations and protected database integrity.

## 12. Final Database Validation

| Validation | Actual Result | Status |
|---|---:|---|
| Student records | 10 | PASS |
| Course records | 5 | PASS |
| Enrollment records | 15 | PASS |
| Payment records | 15 | PASS |
| Total constraints | 22 | PASS |
| Orphan student references | 0 | PASS |
| Orphan course references | 0 | PASS |
| Orphan payment references | 0 | PASS |
| Invalid course fees | 0 | PASS |
| Invalid test enrollment records | 0 | PASS |
| Duplicate student emails | 0 | PASS |
| Successful payment revenue | INR 144,000 | PASS |

All reported validation checks passed.

## 13. Execution Instructions

Open MySQL Workbench and connect to the local MySQL server.

Execute the SQL files in the following order:

1. 01-schema.sql
2. 02-seed.sql
3. 03-crud-operations.sql
4. 04-analytics-queries.sql
5. 05-views-indexes.sql
6. 06-transactions.sql
7. 07-validation.sql
8. 08-constraint-tests.sql

The schema, seed and index creation scripts are intended for initial setup. Repeated execution against an existing database may produce duplicate-object or duplicate-record errors.

For 08-constraint-tests.sql, execute each negative test separately and explicitly execute its ROLLBACK statement after the expected error. Execute the final validation query after completing all tests.

## 14. Technical Evidence

The evidence directory contains screenshots demonstrating:

- Database and table creation
- Sample data insertion
- CRUD operations
- INNER JOIN and LEFT JOIN
- Course enrollment analytics
- Outstanding payment analytics
- Database view execution
- Index creation and EXPLAIN execution plan
- Successful COMMIT transaction
- ROLLBACK validation
- Database constraint summary
- Referential integrity validation
- Negative constraint testing
- Final post-test database validation

## 15. Key Learnings

- Relational database design and table relationships.
- Primary keys, foreign keys, UNIQUE and CHECK constraints.
- SQL CRUD operations and filtering.
- INNER JOIN, LEFT JOIN and subqueries.
- Aggregate functions, GROUP BY and HAVING.
- Database views and composite indexing.
- Transaction management and ACID properties.
- Database integrity testing and validation.
- SQL project documentation and version control.

## 16. Conclusion

The Online Course Enrollment and Analytics Management System was implemented using MySQL to manage students, courses, enrollments and payments.

The system demonstrates the required SQL operations, analytical reports, database constraints, indexing and transaction management. Final validation confirmed the expected record counts, successful payment revenue and referential integrity.

**Implementation Status: Completed**

**Database Validation Status: PASSED**