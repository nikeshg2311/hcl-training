# Day 21 – Views, Indexing and Constraints

## 1. Objective

Understand and implement database constraints, indexes and SQL views using MySQL, and apply these concepts to the JFS-27 IT Helpdesk project.

## 2. Concepts Covered

- PRIMARY KEY
- FOREIGN KEY
- UNIQUE
- NOT NULL
- CHECK
- DEFAULT
- Referential integrity
- Transaction management and ROLLBACK
- Single-column and composite indexes
- BTREE indexes
- EXPLAIN query execution plans
- Index selectivity
- SQL views
- Conditional aggregation

## 3. Technologies Used

- MySQL 8.0
- MySQL Workbench
- Visual Studio Code
- Git and GitHub
- Windows PowerShell

## 4. Daily Hands-On Implementation

Database: `hcl_day20_ecommerce_db`

The existing Day 20 e-commerce database was used to demonstrate constraints, indexing and views.

### 4.1 Constraints

Database constraints were implemented and tested to prevent invalid data and maintain referential integrity.

Foreign key testing demonstrated that a customer cannot be deleted while an associated order exists.

MySQL returned Error Code 1451 when the parent deletion was attempted.

Transaction rollback was verified by confirming that the temporary customer and order records were removed.

### 4.2 Indexing

Composite index created:

`idx_orders_status_date`

Columns:

- status
- order_date

EXPLAIN was used to compare execution plans.

| Query | Access type | Estimated rows | Index used |
|---|---|---:|---|
| Completed orders before indexing | ALL | 16 | No |
| Completed orders after indexing | ALL | 16 | No |
| Pending orders after indexing | range | 1 | Yes |

MySQL considered the composite index for completed orders but selected a full table scan.

The more selective pending-orders query successfully used the composite index.

This demonstrates that creating an index does not guarantee that the query optimizer will use it.

### 4.3 E-Commerce View

View created: `vw_category_sales`

The view provides category-wise sales information, including order counts, quantities and revenue.

| Category | Revenue |
|---|---:|
| Electronics | 102500 |
| Home Appliances | 14100 |
| Clothing | 10200 |
| Books | 6000 |
| Sports | 5200 |
| Total | 138000 |

The total revenue was successfully validated against the expected dataset.

## 5. Project Implementation – JFS-27 IT Helpdesk

Database: `jfs27_it_helpdesk`

The existing project database was enhanced with additional constraints, composite indexes and reusable reporting views.

### 5.1 Project Constraints

Nine additional CHECK constraints were implemented to prevent:

1. Blank user names
2. Invalid email formats
3. Blank ticket titles
4. Blank ticket descriptions
5. Invalid ticket closure times
6. Blank category names
7. Blank support group names
8. Blank knowledge base article titles
9. Blank comments

Existing records were checked before applying the constraints.

All nine negative constraint tests successfully rejected invalid records with MySQL Error Code 3819.

### Final Constraint Summary

| Constraint type | Count |
|---|---:|
| PRIMARY KEY | 12 |
| FOREIGN KEY | 15 |
| UNIQUE | 5 |
| CHECK | 17 |
| Total | 49 |

### 5.2 Project Indexes

Three composite BTREE indexes were created.

**Index 1: `idx_ticket_status_priority_date`**

Columns: status, priority, created_at

Purpose: Efficient filtering and ordering of tickets based on status and priority.

**Index 2: `idx_ticket_group_status_date`**

Columns: group_id, status, created_at

Purpose: Efficient retrieval of tickets belonging to a particular support group and status.

**Index 3: `idx_assignment_agent_active`**

Columns: agent_id, unassigned_at

Purpose: Efficient retrieval of active agent assignments.

### 5.3 EXPLAIN Comparison

| Query | Before: estimated rows | After: estimated rows |
|---|---:|---:|
| Open critical tickets | 40 | 5 |
| Support group tickets | 2 | 1 |
| Active agent assignments | 2 | 1 |

All three queries used the newly created composite indexes after indexing.

The first two queries no longer reported filesort and used backward index scans.

These results demonstrate improvements in estimated query access efficiency. They are not measured execution-time benchmarks.

### 5.4 Project Views

#### View 1: `vw_ticket_details`

Provides consolidated ticket information using related project tables.

Validation:

- Original tickets: 40
- View records: 40
- Result: PASS

#### View 2: `vw_agent_workload`

Provides agent-wise workload statistics.

| Metric | Result |
|---|---:|
| Total agents | 20 |
| Total agent-ticket associations | 40 |
| Completed assigned tickets | 20 |
| Active assigned tickets | 20 |

#### View 3: `vw_sla_monitoring`

Provides support group-wise SLA monitoring statistics.

| Metric | Result |
|---|---:|
| Support groups | 20 |
| Tickets | 40 |
| SLA events | 80 |
| Completed events | 60 |
| Pending events | 20 |
| Recorded breaches | 0 |
| Completed-event compliance | 100% |

### Consolidated View Validation

| View | Expected rows | Actual rows | Result |
|---|---:|---:|---|
| Ticket Details | 40 | 40 | PASS |
| Agent Workload | 20 | 20 | PASS |
| SLA Monitoring | 20 | 20 | PASS |

## 6. Final Database Integrity Verification

All original table record counts were verified after constraint testing.

| Database | Tables | Expected records | Actual records |
|---|---:|---:|---:|
| E-Commerce | 7 | 81 | 81 |
| JFS-27 IT Helpdesk | 12 | 402 | 402 |
| Total | 19 | 483 | 483 |

### Final Consolidated Tests

| Validation | Expected | Actual | Result |
|---|---:|---:|---|
| E-Commerce Customers | 10 | 10 | PASS |
| E-Commerce Orders | 15 | 15 | PASS |
| E-Commerce Revenue | 138000 | 138000 | PASS |
| JFS-27 Users | 42 | 42 | PASS |
| JFS-27 Tickets | 40 | 40 | PASS |
| JFS-27 Assignments | 40 | 40 | PASS |
| JFS-27 SLA Events | 80 | 80 | PASS |

All seven consolidated validation tests passed.

## 7. Execution Instructions

1. Ensure MySQL Server is running.
2. Open MySQL Workbench.
3. Prepare the Day 19 JFS-27 database and Day 20 e-commerce database using their respective schema and seed scripts if not already available.
4. Execute the Day 21 constraint migration scripts.
5. Execute the constraint test statements individually.
6. Compare EXPLAIN results before and after creating indexes.
7. Execute the view creation scripts.
8. Execute the validation queries.

Constraint and index creation statements should be executed only once against the prepared databases.

Negative constraint tests intentionally produce errors and should not be treated as unexpected failures.

## 8. Important Learnings

- Constraints enforce data integrity at the database level.
- Foreign keys prevent invalid relationships between tables.
- CHECK constraints reject values that violate business rules.
- Composite indexes support queries filtering on multiple columns.
- Column order matters in composite indexes.
- MySQL chooses execution plans based on estimated cost and selectivity.
- EXPLAIN helps identify table scans, index usage and sorting operations.
- Views simplify complex reporting queries.
- Transactions and rollback help safely test database operations.

## 9. Limitations

- Index performance was evaluated using a small sample dataset.
- EXPLAIN row estimates are not actual execution-time measurements.
- Production-scale performance requirements have not yet been verified.
- SLA monitoring uses stored breach flags and does not calculate business-hour deadlines.
- Agent workload statistics do not independently identify which agent resolved a ticket.
- Email validation is a basic database-level format check.
- Record count and revenue verification do not establish that every individual field is unchanged.
- This implementation focuses on the database layer rather than Java application integration.

## 10. Technical Evidence

The evidence folder contains screenshots demonstrating constraint enforcement, index creation, EXPLAIN comparisons, view validation and final database integrity checks.

## 11. Conclusion

Successfully implemented and tested database constraints, composite indexes and reusable SQL views.

The JFS-27 IT Helpdesk database now supports stronger data validation, improved query access plans and reusable reporting views for ticket details, agent workload and SLA monitoring.

All final consolidated database validation tests passed.

## 12. Git Commit

Planned commit message:

`day-21: views-indexing-constraints`