# Transaction Behavior

## Assignment 5 – SQL and Database

### 1. Introduction

Transaction management ensures that database operations are performed reliably while maintaining data consistency and integrity.

The Course Enrollment Management System demonstrates transaction management using MySQL and the InnoDB storage engine.

### 2. Transaction Commands

| Command | Purpose |
|---|---|
| START TRANSACTION | Begins a new transaction |
| COMMIT | Permanently saves transaction changes |
| ROLLBACK | Reverses uncommitted transaction changes |

### 3. Initial Database State

The transaction demonstration uses enrollment ID 1001.

| Attribute | Initial Value |
|---|---:|
| Enrollment ID | 1001 |
| Original marks | 85.00 |
| Total students | 10 |
| Total courses | 5 |
| Total enrollments | 15 |

### 4. COMMIT Demonstration

The marks of enrollment ID 1001 are updated from 85 to 95.

```sql
START TRANSACTION;

UPDATE enrollment
SET marks = 95
WHERE enrollment_id = 1001;

COMMIT;
```

After executing COMMIT, the updated marks are permanently saved in the database.

| Parameter | Result |
|---|---:|
| Original marks | 85 |
| Updated marks | 95 |
| Expected marks | 95 |
| Actual marks | 95 |
| Validation | PASS |

This demonstrates that committed changes are retained in the database.

### 5. ROLLBACK Demonstration

A new transaction temporarily changes the marks from 95 to 40.

```sql
START TRANSACTION;

UPDATE enrollment
SET marks = 40
WHERE enrollment_id = 1001;

SELECT enrollment_id, marks
FROM enrollment
WHERE enrollment_id = 1001;

ROLLBACK;
```

After executing ROLLBACK, the uncommitted update is reversed, restoring the previously committed value of 95.

| Parameter | Result |
|---|---:|
| Previously committed marks | 95 |
| Temporary marks | 40 |
| Expected marks after rollback | 95 |
| Actual marks after rollback | 95 |
| Validation | PASS |

This demonstrates that unwanted uncommitted changes can be reversed.

### 6. Restoration of Original Data

After completing both demonstrations, the original marks are restored to maintain the initial sample dataset.

```sql
START TRANSACTION;

UPDATE enrollment
SET marks = 85
WHERE enrollment_id = 1001;

COMMIT;
```

### 7. ACID Properties

#### Atomicity

A transaction is treated as a single logical unit of work. Its changes can be committed or rolled back together.

#### Consistency

Transactions must preserve database rules and constraints, ensuring that the database remains in a valid state.

#### Isolation

Concurrent transactions are managed according to the configured isolation level to prevent unwanted interference.

#### Durability

Once a transaction is committed, its changes are intended to survive subsequent system failures.

The implemented demonstration directly verifies COMMIT, ROLLBACK and restoration of data. Concurrent transaction isolation and crash recovery are not separately tested.

### 8. Final Database Validation

| Validation | Expected | Actual | Status |
|---|---:|---:|---|
| Total students | 10 | 10 | PASS |
| Total courses | 5 | 5 | PASS |
| Total enrollments | 15 | 15 | PASS |
| Restored marks | 85 | 85 | PASS |

Final transaction validation: **PASS**

### 9. Technical Evidence

The following screenshots demonstrate successful transaction execution:

- `evidence/11-transaction-commit.png`
- `evidence/12-transaction-rollback.png`
- `evidence/13-transaction-final-validation.png`

### 10. Implementation File

The complete transaction demonstration is available in:

`sql/06-transactions.sql`

### 11. Conclusion

The transaction demonstration successfully verifies that COMMIT saves changes and ROLLBACK reverses uncommitted changes. The original marks and expected record counts were restored after testing, demonstrating reliable transaction management within the Course Enrollment Management System.