-- Day 22: Transactions
-- Session B - Concurrency Demonstration
-- Execute individual sections in the specified order.
-- Do not execute the entire file at once.

USE hcl_day22_bank_db;

SELECT CONNECTION_ID() AS session_id,
       @@session.transaction_isolation AS isolation_level,
       @@session.autocommit AS autocommit_status;

-- ==========================================
-- TEST 4: Lost update demonstration
-- ==========================================

-- B1: Read initial balance after A1
START TRANSACTION;

SELECT account_id, balance
FROM accounts
WHERE account_id = 101;

-- Wait until Session A completes A2.

-- B2: Overwrite using stale balance
UPDATE accounts
SET balance = 5000
WHERE account_id = 101;

COMMIT;

SELECT account_id, balance
FROM accounts
WHERE account_id = 101;

-- Incorrect final balance: 5000.00
-- Correct expected balance: 4000.00
-- Lost update amount: 1000.00

-- ==========================================
-- TEST 5: Prevent lost update using row locking
-- ==========================================

-- B3: Attempt to acquire lock after A4
SET SESSION innodb_lock_wait_timeout = 300;

START TRANSACTION;

SELECT account_id, balance
FROM accounts
WHERE account_id = 101
FOR UPDATE;

-- Query waits until Session A commits A5.
-- Updated balance received: 6000.00

-- B4: Withdraw Rs.2000 using latest balance
UPDATE accounts
SET balance = 4000
WHERE account_id = 101;

COMMIT;

SELECT account_id, balance
FROM accounts
WHERE account_id = 101;

-- Correct final balance: 4000.00
-- No lost update.