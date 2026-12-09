# Day 22 – Transactions

## 1. Overview

- Week: 4
- Sprint: 2
- Module: 5
- Topic: Transactions
- Project: JFS-27 IT Helpdesk & Service Desk Ticketing

The objective of this session is to understand database transactions, ACID properties, transaction isolation, concurrency problems and rollback mechanisms using MySQL.

## 2. Learning Objectives

- Understand database transactions and ACID properties.
- Implement START TRANSACTION, COMMIT and ROLLBACK.
- Understand autocommit behavior.
- Implement partial rollback using SAVEPOINT.
- Understand transaction isolation levels.
- Demonstrate the lost update problem using two MySQL sessions.
- Prevent lost updates using SELECT FOR UPDATE.
- Apply transactions to critical IT Helpdesk operations.
- Verify database consistency after transaction failures.

## 3. Technologies Used

- MySQL 8.0
- MySQL Workbench
- MySQL Command Line Client
- Visual Studio Code
- Windows PowerShell
- Git and GitHub

## 4. Concepts Covered

### 4.1 Database Transactions

A transaction is a group of database operations treated as a single logical unit of work.

Transactions ensure that related operations are completed together or reverted when a failure occurs.

### 4.2 ACID Properties

| Property | Description |
|---|---|
| Atomicity | All operations in a transaction succeed together or are rolled back. |
| Consistency | Transactions preserve database rules and integrity constraints. |
| Isolation | Concurrent transactions are controlled according to the selected isolation level. |
| Durability | Successfully committed changes survive subsequent failures under normal durability guarantees. |

### 4.3 Transaction Control Commands

| Command | Purpose |
|---|---|
| START TRANSACTION | Begins a transaction. |
| COMMIT | Saves transaction changes permanently. |
| ROLLBACK | Reverts uncommitted transaction changes. |
| SAVEPOINT | Creates an intermediate recovery point. |
| ROLLBACK TO SAVEPOINT | Reverts changes made after a specified savepoint. |
| SELECT FOR UPDATE | Locks selected records for subsequent transactional updates. |

### 4.4 Autocommit

MySQL enables autocommit by default. Individual statements outside an explicit transaction are normally committed automatically.

START TRANSACTION allows multiple operations to be grouped into a single transaction.

### 4.5 Concurrency Problems

- Dirty Read: Reading changes that another transaction has not committed.
- Non-repeatable Read: Reading the same record twice and obtaining different committed values.
- Phantom Read: Repeating a range query and observing a changed set of matching records.
- Lost Update: One transaction overwrites a change made by another transaction using an outdated value.

### 4.6 Transaction Isolation Levels

| Isolation Level | Description |
|---|---|
| READ UNCOMMITTED | Allows reading uncommitted changes. |
| READ COMMITTED | Reads committed data. |
| REPEATABLE READ | Provides consistent snapshot reads within a transaction. |
| SERIALIZABLE | Provides the strictest standard transaction isolation level. |

The two MySQL sessions used REPEATABLE READ isolation with autocommit enabled before explicit transactions were started.

## 5. Daily Hands-on Task – Bank Transfer Lab

### 5.1 Database Setup

Database: hcl_day22_bank_db

The accounts table contains:

- account_id
- account_holder
- balance

A CHECK constraint prevents negative account balances.

Initial dataset:

- Total accounts: 4
- Total balance: 35000.00

### 5.2 Successful Bank Transfer Using COMMIT

A transfer of 2000 was performed between two accounts within a single transaction.

The amount was deducted from the sender and credited to the receiver before executing COMMIT.

Result:

- Both updates executed successfully.
- Transaction committed successfully.
- Total balance remained 35000.00.
- Consistency validation: PASS.

### 5.3 Forced Failure Using ROLLBACK

A transaction was started and an account balance was temporarily reduced.

An intentional update attempted to set another account balance to a negative value.

MySQL rejected the invalid update with Error Code 3819 because it violated the CHECK constraint.

ROLLBACK was explicitly executed to undo the earlier successful update.

Result:

- Invalid balance rejected.
- Earlier balance modification reverted.
- Total balance remained 35000.00.
- Rollback validation: PASS.

### 5.4 Partial Rollback Using SAVEPOINT

Multiple transfer operations were performed within a transaction.

A SAVEPOINT was created after the first transfer. Subsequent changes were reverted using ROLLBACK TO SAVEPOINT.

The remaining valid changes were committed.

Result:

- First transfer preserved.
- Subsequent transfer reverted.
- Total balance remained 35000.00.
- Savepoint validation: PASS.

## 6. Two-Session Concurrency Demonstration

Two independent MySQL command-line sessions were used to demonstrate concurrent transactions.

| Session | Connection ID | Isolation Level |
|---|---|---|
| Session A | 34 | REPEATABLE READ |
| Session B | 35 | REPEATABLE READ |

### 6.1 Lost Update Problem

Both sessions initially read the balance of Account 101 as 7000.

| Operation | Balance |
|---|---:|
| Initial balance | 7000 |
| Session A withdrawal | 1000 |
| Session A committed balance | 6000 |
| Session B withdrawal | 2000 |
| Actual final balance | 5000 |
| Correct expected balance | 4000 |

Session B calculated its update using the outdated initial balance.

Consequently, the withdrawal performed by Session A was overwritten.

The lost update problem was successfully demonstrated.

### 6.2 Preventing Lost Updates Using SELECT FOR UPDATE

The account balance was reset to the concurrency test baseline of 7000.

Session A started a transaction and locked Account 101 using SELECT FOR UPDATE.

Session