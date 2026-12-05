# Day 18 — Relational Database Concepts

## Training Overview

- **Training:** HCL Java Full Stack Development
- **Week:** 3
- **Sprint:** 2
- **Module:** 5
- **Topic:** Relational Database Concepts
- **Project:** JFS-27 — IT Helpdesk & Service Desk Ticketing

## 1. Learning Objectives

- Understand relational database fundamentals.
- Understand primary, candidate, foreign and composite keys.
- Identify database relationships and cardinalities.
- Understand insertion, update and deletion anomalies.
- Perform normalization from UNF to 3NF.
- Understand RDBMS and NoSQL use cases.
- Design entity relationship diagrams.
- Apply relational database concepts to the JFS-27 project.

## 2. Concepts Covered

### Relational Database

A relational database organizes data into tables consisting of rows and columns. Relationships between tables are established using keys.

### Database Keys

| Key | Description |
|---|---|
| Primary Key | Uniquely identifies each record |
| Candidate Key | Minimal attribute set capable of uniquely identifying a record |
| Foreign Key | References a candidate key in another or the same table |
| Composite Key | A key consisting of multiple attributes |
| Unique Key | Enforces uniqueness according to database constraints |

### Relationships

| Relationship | Description |
|---|---|
| One-to-One (1:1) | One record relates to at most one record on the other side |
| One-to-Many (1:N) | One record can relate to multiple records |
| Many-to-Many (M:N) | Multiple records can relate to multiple records |
| Junction Table | Resolves a many-to-many relationship using foreign keys |

## 3. Daily Hands-on Task — Normalization Workshop

A college registration dataset containing student, course, faculty, fee and registration information was normalized step-by-step.

### Unnormalized Form (UNF)

The original dataset contained five student records with multiple course IDs, course names, faculty details and fees stored in individual cells.

Problems identified:

- Repeating groups.
- Non-atomic values.
- Data redundancy.
- Insertion anomalies.
- Update anomalies.
- Deletion anomalies.

### First Normal Form (1NF)

- Removed repeating groups.
- Converted multivalued attributes into atomic values.
- Converted five UNF records into ten registration records.
- Identified Student_ID and Course_ID as the composite primary key.
- Partial and transitive dependencies remained.

### Second Normal Form (2NF)

Removed partial dependencies by decomposing the original table into:

1. Student
2. Course
3. Registration

Faculty_Name still depended on Faculty_ID, resulting in a transitive dependency within the Course table.

### Third Normal Form (3NF)

Removed the transitive dependency by introducing a separate Faculty table.

Final normalized tables:

| Table | Primary Key | Foreign Key |
|---|---|---|
| Student | Student_ID | None |
| Faculty | Faculty_ID | None |
| Course | Course_ID | Faculty_ID |
| Registration | Student_ID, Course_ID | Student_ID, Course_ID |

### Final Record Counts

| Table | Records |
|---|---:|
| Student | 5 |
| Faculty | 3 |
| Course | 4 |
| Registration | 10 |

All ten original registration relationships are preserved.

The final design satisfies 3NF under the documented functional dependencies and business rules.

## 4. Normalization Workbook

The Excel workbook contains seven worksheets:

1. 01_UNF
2. 02_Anomalies
3. 03_1NF
4. 04_2NF
5. 05_3NF
6. 06_Key_Justification
7. 07_RDBMS_vs_NoSQL

[View Normalization Workbook](normalization/college-registrations.xlsx)

## 5. College Registration ER Diagram

Relationships:

- Student to Registration — One-to-Many.
- Course to Registration — One-to-Many.
- Faculty to Course — One-to-Many.
- Student to Course — Many-to-Many through Registration.

The Registration table uses a composite primary key to prevent duplicate student-course registrations.

![College Registration ER Diagram](diagrams/college-registration-er.png)

[Editable ER Diagram](diagrams/college-registration-er.drawio)

## 6. RDBMS vs NoSQL

| Feature | RDBMS | NoSQL |
|---|---|---|
| Data Model | Relational tables | Document, key-value, graph or wide-column |
| Schema | Structured schema | Often flexible schema |
| Relationships | Foreign keys and joins | Model-specific relationships |
| Normalization | Commonly normalized | Often denormalized |
| Query Language | SQL | Database-specific languages or APIs |
| Examples | MySQL, PostgreSQL | MongoDB, Redis |

MySQL is proposed for the JFS-27 project because it contains structured and highly related data requiring referential integrity, reliable transactions and reporting capabilities.

## 7. Project Task — JFS-27 IT Helpdesk

Designed a logical ER diagram based on the original project specification.

### Core Entities

1. app_user
2. ticket
3. category
4. support_group
5. assignment
6. comment
7. sla_policy
8. sla_event
9. kb_article
10. csat

### Additional Junction Tables

11. support_group_member
12. ticket_kb_article

The additional junction tables resolve many-to-many relationships and prevent duplicate associations through composite primary keys.

### Project ER Diagram

![JFS-27 IT Helpdesk ER Diagram](diagrams/jfs-27-it-helpdesk-er.png)

[Editable Project ER Diagram](diagrams/jfs-27-it-helpdesk-er.drawio)

[Detailed Database Design and Key Justification](diagrams/project-database-design.md)

### Project Design Highlights

- Separate tables for users, categories and support groups.
- Ticket assignment and reassignment history.
- SLA policy and event tracking.
- Public comments and internal notes.
- Knowledge-base article integration.
- Optional customer satisfaction feedback.
- Primary, foreign, composite and unique keys.
- Normalized logical database structure.

### Design Scope

The current design represents the proposed core logical database schema. Attachments, ticket merging, status history and working-hours calendars are future schema extensions.

Database implementation, SQL constraint enforcement and performance testing are not part of this day's task.

## 8. Tools Used

- Microsoft Excel — Normalization worksheet.
- Draw.io — Entity relationship diagrams.
- Mermaid — Code-based ER diagram generation.
- Visual Studio Code — Documentation.
- Git and GitHub — Version control.

## 9. Deliverables

- Normalization workbook containing seven worksheets.
- College Registration ER diagram in editable and PNG formats.
- JFS-27 IT Helpdesk ER diagram in editable and PNG formats.
- Project database design justification.
- Essential technical evidence.
- README documentation.

## 10. Learning Outcomes

- Understood relational database concepts and relationships.
- Identified different types of database keys.
- Identified insertion, update and deletion anomalies.
- Performed normalization from UNF to 3NF.
- Understood partial and transitive dependencies.
- Designed ER diagrams using Mermaid and Draw.io.
- Resolved many-to-many relationships using junction tables.
- Applied database normalization concepts to a real-world IT Helpdesk project.
- Justified the selection of an RDBMS for the project.

## 11. Completion Criteria

The college registration dataset has been normalized to 3NF with justified keys and relationships.

The JFS-27 project ER diagram includes all ten specified core entities and two additional junction tables, with documented relationships, cardinalities and design assumptions.