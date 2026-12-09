-- Day 22: Transactions
-- Session A - Concurrency Demonstration
-- Execute individual sections in the specified order.
-- Do not execute the entire file at once.

USE hcl_day22_bank_db;

SELECT CONNECTION_ID() AS session_id,
       @@session.transaction_isolation AS isolation_level,
       @@session.autocommit AS autocommit_status;

-- ==========================================
-- TEST 4: Lost update demonstration
-- ==========================================

-- A1: Read initial balance
START TRANSACTION;

SELECT account_id, balance
FROM accounts
WHERE account_id = 101;

-- Wait until Session B completes B1.

-- A2: Withdraw Rs.1000 using previously read balance
UPDATE accounts
SET balance = 6000
WHERE account_id = 101;

COMMIT;

SELECT account_id, balance
FROM accounts
WHERE account_id = 101;

-- Allow Session B to complete B2.

-- ==========================================
-- TEST 5: Prevent lost update using row locking
-- ==========================================

-- A3: Restore initial test balance
START TRANSACTION;

UPDATE accounts
SET balance = 7000
WHERE account_id = 101;

COMMIT;

SELECT account_id, balance
FROM accounts
WHERE account_id = 101;

-- A4: Acquire exclusive row lock
START TRANSACTION;

SELECT account_id, balance
FROM accounts
WHERE account_id = 101
FOR UPDATE;

-- Execute B3 in Session B.
-- Session B must wait for Session A.

-- A5: Update balance and release lock
UPDATE accounts
SET balance = 6000
WHERE account_id = 101;

COMMIT;

-- Wait until Session B completes B4.

-- A6: Verify correct final balance
SELECT account_id, balance
FROM accounts
WHERE account_id = 101;

-- Expected balance: 4000.00

-- A7: Restore sample data
START TRANSACTION;

UPDATE accounts
SET balance = 7000
WHERE account_id = 101;

COMMIT;

SELECT * FROM accounts;

SELECT COUNT(*) AS total_accounts,
       SUM(balance) AS total_balance
FROM accounts;

-- Expected: 4 accounts, total balance 35000.00