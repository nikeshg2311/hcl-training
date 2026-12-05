# JFS-27 IT Helpdesk — Database Design

## 1. Objective

Design a normalized relational database for the IT Helpdesk and Service Desk Ticketing System that supports ticket management, agent assignment, SLA tracking, knowledge-base integration and customer satisfaction feedback.

## 2. Database Selection

Recommended database: MySQL (RDBMS).

Reasons:

- Structured and highly related data.
- Primary and foreign key constraints.
- Referential integrity.
- ACID transaction support.
- SQL joins and aggregate functions.
- Integration with JDBC and Spring Data JPA.
- Efficient ticket retrieval through appropriate indexing and pagination.

## 3. Entity and Primary Key Justification

| Entity | Primary Key | Purpose |
|---|---|---|
| app_user | user_id | Stores user information and roles |
| ticket | ticket_id | Stores IT support requests |
| category | category_id | Classifies tickets |
| support_group | group_id | Stores support teams |
| assignment | assignment_id | Maintains assignment history |
| comment | comment_id | Stores public comments and internal notes |
| sla_policy | policy_id | Defines SLA time limits |
| sla_event | event_id | Tracks SLA events and breaches |
| kb_article | article_id | Stores knowledge-base articles |
| csat | csat_id | Stores customer satisfaction feedback |
| support_group_member | group_id, user_id | Connects users and support groups |
| ticket_kb_article | ticket_id, article_id | Connects tickets and KB articles |

## 4. Foreign Key Justification

| Table | Foreign Key | Referenced Table |
|---|---|---|
| ticket | requester_id | app_user |
| ticket | category_id | category |
| ticket | group_id | support_group |
| ticket | policy_id | sla_policy |
| assignment | ticket_id | ticket |
| assignment | agent_id | app_user |
| comment | ticket_id | ticket |
| comment | author_id | app_user |
| sla_event | ticket_id | ticket |
| kb_article | author_id | app_user |
| csat | ticket_id | ticket |
| support_group_member | group_id | support_group |
| support_group_member | user_id | app_user |
| ticket_kb_article | ticket_id | ticket |
| ticket_kb_article | article_id | kb_article |

Foreign keys maintain referential integrity and prevent references to nonexistent records when enforced by the database.

## 5. Relationships and Cardinalities

| Parent Entity | Related Entity | Cardinality |
|---|---|---|
| app_user | ticket | 1:N |
| category | ticket | 1:N |
| support_group | ticket | 1:N |
| sla_policy | ticket | 1:N |
| ticket | assignment | 1:N |
| app_user | assignment | 1:N |
| ticket | comment | 1:N |
| app_user | comment | 1:N |
| ticket | sla_event | 1:N |
| app_user | kb_article | 1:N |
| ticket | csat | 1:0..1 |
| app_user | support_group | M:N |
| ticket | kb_article | M:N |

Many-to-many relationships are resolved using junction tables.

## 6. Normalization Justification

### First Normal Form (1NF)

- Each attribute stores an atomic value.
- Repeating groups are eliminated.
- Each record can be uniquely identified.
- Multiple assignments, comments and articles are represented using separate records.

### Second Normal Form (2NF)

- The design satisfies 1NF.
- Non-key attributes depend on the complete candidate key.
- Junction tables use composite primary keys.
- joined_at depends on the combination of group_id and user_id.
- linked_at depends on the combination of ticket_id and article_id.

### Third Normal Form (3NF)

- The design satisfies 2NF.
- Under the assumed functional dependencies, non-key attributes do not depend transitively on candidate keys.
- User details are stored in app_user instead of being repeated in ticket records.
- Category details are stored separately in category.
- Support group details are stored separately in support_group.
- SLA policy details are stored separately in sla_policy.
- Knowledge-base content is stored separately in kb_article.

The proposed core schema satisfies 3NF under the documented business rules.

## 7. Business Rules and Assumptions

1. Every user has a unique user ID and email address.
2. Every ticket has exactly one requester.
3. Every ticket belongs to one category and support group.
4. Every ticket follows one SLA policy.
5. A ticket can have multiple assignment records.
6. An agent can belong to multiple support groups.
7. A ticket can contain multiple comments.
8. Comments can be public or internal.
9. A ticket can have multiple SLA events.
10. A ticket can reference multiple knowledge-base articles.
11. A knowledge-base article can be referenced by multiple tickets.
12. A ticket can receive at most one CSAT response.
13. Composite primary keys prevent duplicate junction table records.
14. Passwords must be stored as secure hashes.
15. Internal comments must not be accessible to requesters.

## 8. Project Requirements Mapping

| Requirement | Supporting Entities |
|---|---|
| Ticket creation | ticket, app_user, category |
| Automatic agent assignment | assignment, support_group, support_group_member |
| Status and priority updates | ticket |
| Internal notes and public comments | comment |
| SLA tracking | sla_policy, sla_event |
| Ticket reassignment | assignment |
| Knowledge-base integration | kb_article, ticket_kb_article |
| Customer satisfaction survey | csat |
| Agent performance reporting | assignment, ticket, sla_event, csat |

## 9. Proposed Performance and Security Measures

- Index frequently queried foreign keys.
- Index ticket status, priority and creation date based on query patterns.
- Use pagination for large ticket lists.
- Enforce role-based access control.
- Restrict internal comment visibility at the service and API layers.
- Use transactions for related database updates.
- Validate CSAT ratings and other business constraints.
- Prevent duplicate records using unique constraints.

These are proposed implementation measures and have not yet been performance-tested.

## 10. Future Schema Extensions

The current ER diagram represents the core logical database design.

Additional implementation requirements include:

- Ticket attachment metadata.
- Ticket merge relationships.
- Ticket status history and reopening history.
- Working-hours and holiday calendars for SLA calculations.
- Enforcement of agent membership and active assignment constraints.

## 11. ER Diagram

![JFS-27 IT Helpdesk ER Diagram](jfs-27-it-helpdesk-er.png)

## 12. Conclusion

The proposed relational database design includes all ten core entities from the project specification and two additional junction tables.

Normalization reduces unnecessary redundancy, while primary keys, foreign keys and unique constraints support data integrity.

The design provides a foundation for implementing the JFS-27 IT Helpdesk application using Java, Spring Boot and MySQL.code README.md