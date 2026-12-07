# Day 19 - CRUD Operations

## Training Details

- Program: HCLTech Java Full Stack Training
- Week: 4
- Sprint: 2
- Module: 5
- Topic: CRUD Operations
- Project: JFS-27 IT Helpdesk and Service Desk Ticketing

## 1. Objective

Understand and implement relational database operations using
MySQL, including table creation, constraints, data insertion,
filtering, sorting, updating, deleting and transaction management.

Convert the Day 18 project ER diagram into a working relational
database with sample data and project-specific SQL operations.

## 2. Technologies Used

- MySQL Community Server 8.0.44
- MySQL Workbench
- MySQL Command Line Client
- Visual Studio Code
- Windows PowerShell
- Git and GitHub

## 3. Concepts Covered

### DDL - Data Definition Language

DDL commands define or modify database structures.

- CREATE
- ALTER
- DROP
- TRUNCATE

The schema scripts demonstrate CREATE DATABASE and CREATE TABLE.

### DML - Data Manipulation Language

DML commands manipulate records stored in tables.

- INSERT
- UPDATE
- DELETE

### DQL - Data Query Language

SELECT retrieves records from database tables.

### TCL - Transaction Control Language

- START TRANSACTION
- COMMIT
- ROLLBACK

Transactions help maintain data consistency and allow
uncommitted changes to be reversed.

### Filtering and Sorting

- WHERE
- AND
- OR
- IN
- BETWEEN
- LIKE
- IS NULL
- ORDER BY
- ASC and DESC
- LIMIT

### Database Constraints

- PRIMARY KEY
- FOREIGN KEY
- UNIQUE
- NOT NULL
- DEFAULT
- CHECK
- Composite primary keys
- AUTO_INCREMENT

### Additional SQL Concepts

- INSERT INTO SELECT
- CONCAT()
- MOD()
- CASE expressions
- DATE_ADD()
- COUNT()
- GROUP BY
- UNION ALL

## 4. Daily Hands-on - Employee Database

Database name: hcl_day19_employee_db

### Tables

| Table | Records |
|---|---:|
| departments | 5 |
| employees | 30 |
| Total | 35 |

The departments and employees tables have a one-to-many
relationship through the department_id foreign key.

Employees without an assigned department have NULL values.

### Filtering and Sorting Results

| Query | Description | Actual Rows |
|---|---|---:|
| Q1 | All employees | 30 |
| Q2 | Salary above 50000 | 12 |
| Q3 | Salary between 40000 and 60000 | 13 |
| Q4 | Names starting with A | 6 |
| Q5 | Employees in departments 1, 2 and 3 | 17 |
| Q6 | Employees without departments | 3 |
| Q7 | Inactive employees | 4 |
| Q8 | Employees hired from 2024 onwards | 13 |
| Q9 | Active IT employees earning above 50000 | 5 |
| Q10 | Employees sorted by salary | 30 |
| Q11 | Top five highest-paid employees | 5 |
| Q12 | Names containing a | 27 |

### CRUD and Transaction Verification

- Inserted temporary employee with ID 131.
- Committed the insertion.
- Temporarily updated employee 101's salary.
- Restored the original salary using ROLLBACK.
- Deleted the temporary employee and committed the deletion.
- Verified that the final employee count remained 30.

| Operation | Result |
|---|---:|
| Original salary | 45000 |
| Updated salary | 50000 |
| Salary after rollback | 45000 |
| Final employee count | 30 |

## 5. Project - JFS-27 IT Helpdesk

Database name: jfs27_it_helpdesk

The relational database implements the 12 entities designed
during Day 18.

### Project Tables and Seed Data

| Table | Purpose | Records |
|---|---|---:|
| app_user | User accounts and roles | 42 |
| category | Ticket classification | 20 |
| support_group | Technical support teams | 20 |
| sla_policy | Response and resolution deadlines | 20 |
| support_group_member | User and group mapping | 20 |
| ticket | Employee support requests | 40 |
| assignment | Agent assignment history | 40 |
| comment | Public comments and internal notes | 40 |
| sla_event | SLA response and resolution events | 80 |
| kb_article | Knowledge-base articles | 20 |
| ticket_kb_article | Ticket and article mapping | 40 |
| csat | Customer satisfaction feedback | 20 |
| Total | | 402 |

Every table contains at least 20 sample records.

### Project Relationships

- Users can raise multiple tickets.
- Categories can classify multiple tickets.
- Support groups can handle multiple tickets.
- SLA policies can govern multiple tickets.
- Users and support groups have a many-to-many relationship.
- Tickets can have multiple assignment records.
- Tickets can have multiple comments.
- Tickets can have multiple SLA events.
- Users can author multiple knowledge-base articles.
- Tickets and knowledge-base articles have a many-to-many
  relationship.
- Each ticket can have at most one CSAT record.

### Project CRUD Operations

| Query | Description | Result |
|---|---|---|
| Q1 | Display all tickets | 40 records |
| Q2 | Display unresolved tickets | 20 records |
| Q3 | Filter high-priority unresolved tickets | 10 records |
| Q4 | Display latest five tickets | 5 records |
| Q5 | Search published knowledge-base articles | 1 record |
| Q6 | Display active assignments | 20 records |
| Q7 | Display recorded SLA breaches | 0 records expected |
| Q8 | Display public comments for ticket 1 | 1 record |
| Q9 | Display positive customer feedback | 14 records |
| Q10 | Group tickets by status | 3 groups |
| Q11 | Create temporary ticket | Successful |
| Q12 | Assign agent to temporary ticket | Successful |
| Q13 | Update ticket status | Successful |
| Q14 | Delete temporary assignment and ticket | Successful |
| Q15 | Roll back temporary operations | Successful |

### Ticket Status Distribution

| Status | Count |
|---|---:|
| CLOSED | 20 |
| OPEN | 10 |
| IN_PROGRESS | 10 |
| Total | 40 |

### Safe Priority Update

Ticket 21 was temporarily updated from HIGH to CRITICAL.
ROLLBACK restored the original HIGH priority.

### Final Project Verification

| Verification | Result |
|---|---:|
| Total tickets | 40 |
| Total assignments | 40 |
| Temporary tickets remaining | 0 |

## 6. Fresh Database Execution Testing

Both sets of SQL scripts were tested using separate databases
to avoid modifying the original training databases.

| Test Database | Result |
|---|---|
| hcl_day19_employee_test_db | Passed |
| jfs27_it_helpdesk_test_db | Passed |

Execution order:

1. schema.sql
2. seed.sql
3. queries.sql

Both test scripts completed without reported SQL errors.

The employee database retained 30 employee records.

The project database retained 40 tickets and 40 assignments,
with no temporary tickets remaining.

## 7. How to Execute

### Using MySQL Workbench

1. Connect to the local MySQL server.
2. Open the required schema.sql file.
3. Execute the complete schema script.
4. Open and execute seed.sql.
5. Open and execute queries.sql.
6. Verify the final result grids.

Repeat the same procedure for both the daily-hands-on and
project folders.

The seed scripts are intended for empty databases.
Executing them repeatedly against populated tables can
cause duplicate primary key errors.

## 8. Folder Structure

    day-19-crud-operations/
    |-- README.md
    |-- daily-hands-on/
    |   |-- schema.sql
    |   |-- seed.sql
    |   |-- queries.sql
    |-- project/
    |   |-- schema.sql
    |   |-- seed.sql
    |   |-- queries.sql
    |-- evidence/

## 9. Technical Evidence

### Employee Database

- [Database Schema](evidence/01-employee-database-schema.png)
- [Seed Data](evidence/02-employee-seed-data.png)
- [Filtering and Sorting](evidence/03-filtering-sorting-queries.png)
- [CRUD and Rollback](evidence/04-crud-transaction-rollback.png)

### JFS-27 Project Database

- [Project Schema](evidence/05-jfs27-database-schema.png)
- [Project Seed Data](evidence/06-jfs27-seed-data-verification.png)
- [Project CRUD Operations](evidence/07-jfs27-crud-operations.png)

### Fresh Execution Testing

- [Employee Fresh Execution](evidence/08-employee-fresh-execution.png)
- [Project Fresh Execution](evidence/09-jfs27-fresh-execution.png)


### Git Submission

- [Git Commit and Push](evidence/10-git-commit-and-push.png)

## 10. Challenges and Resolutions

### MySQL Command Not Recognized

MySQL Server was installed and running, but the executable
was not initially available through the terminal PATH.

The MySQL executable location was identified and configured
for command-line access.

### Unsupported MySQL Client Option

The abort-source-on-error option was not supported by the
installed MySQL client.

The issue was resolved by executing SQL files using Windows
Command Prompt input redirection from PowerShell.

### Referential Integrity

Dependent records must be deleted before their referenced
parent records when restrictive foreign keys are used.

The temporary assignment was deleted before deleting its
associated ticket.

## 11. Design Assumptions and Limitations

- The project uses a single relational database for training.
- All sample records are fictional.
- Password values are non-functional test placeholders.
- SLA calculations use elapsed minutes rather than working hours.
- Stored SLA breach flags do not represent live overdue detection.
- Role-based authorization and internal comment security require
  application-level enforcement.
- Automatic agent assignment and complete lifecycle validation
  will be implemented in later stages.
- Existing Java microservices were not modified.

## 12. Learning Outcomes

- Created relational database schemas using MySQL.
- Implemented primary keys, foreign keys and constraints.
- Inserted sample data while maintaining referential integrity.
- Performed filtering and sorting using SQL.
- Implemented safe CRUD operations using transactions.
- Understood COMMIT and ROLLBACK.
- Converted a logical ER diagram into physical database tables.
- Generated related sample records using INSERT INTO SELECT.
- Verified SQL scripts through fresh database execution.

## 13. Definition of Done

- [x] Employee database schema created
- [x] 30 employee records inserted
- [x] 12 filtering and sorting queries executed
- [x] CRUD and transaction operations demonstrated
- [x] JFS-27 project schema created with 12 tables
- [x] Minimum 20 records inserted into every project table
- [x] Project-specific CRUD queries executed
- [x] Employee fresh execution test passed
- [x] Project fresh execution test passed
- [x] README documentation completed
- [x] Git commit and push completed
