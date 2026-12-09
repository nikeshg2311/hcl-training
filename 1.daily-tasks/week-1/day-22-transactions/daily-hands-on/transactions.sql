-- Day 22: Transactions
-- Bank Transfer Lab

USE hcl_day22_bank_db;

-- ==========================================
-- TEST 1: Successful transfer using COMMIT
-- ==========================================

-- Check balances before transfer
SELECT account_id, account_holder, balance
FROM accounts;

-- Start the transaction
START TRANSACTION;

-- Deduct Rs.2000 from Arun
UPDATE accounts
SET balance = balance - 2000
WHERE account_id = 101;

-- Credit Rs.2000 to Priya
UPDATE accounts
SET balance = balance + 2000
WHERE account_id = 102;

-- Permanently save both changes
COMMIT;

-- Verify balances after transfer
SELECT account_id, account_holder, balance
FROM accounts;

-- Verify database consistency
SELECT
    COUNT(*) AS total_accounts,
    SUM(balance) AS total_balance,
    CASE
        WHEN SUM(balance) = 35000
             AND COUNT(*) = 4
        THEN 'PASS'
        ELSE 'FAIL'
    END AS consistency_status
FROM accounts;

-- ==========================================
-- TEST 2: Forced failure using ROLLBACK
-- ==========================================

-- Check balances before transaction
SELECT account_id, account_holder, balance
FROM accounts;

-- Start transaction
START TRANSACTION;

-- Deduct Rs.3000 from Arun
UPDATE accounts
SET balance = balance - 3000
WHERE account_id = 101;

-- Check temporary balance after deduction
SELECT account_id, account_holder, balance
FROM accounts;

-- Force a failure by violating CHECK constraint
-- Expected error: 3819
UPDATE accounts
SET balance = -100
WHERE account_id = 102;

-- Undo all uncommitted changes
ROLLBACK;

-- Verify restored balances
SELECT account_id, account_holder, balance
FROM accounts;

-- Verify rollback consistency
SELECT
    COUNT(*) AS total_accounts,
    SUM(balance) AS total_balance,
    CASE
        WHEN COUNT(*) = 4
             AND SUM(balance) = 35000
             AND MAX(CASE WHEN account_id = 101
                          THEN balance END) = 8000
             AND MAX(CASE WHEN account_id = 102
                          THEN balance END) = 7000
        THEN 'PASS'
        ELSE 'FAIL'
    END AS rollback_status
FROM accounts;

-- ==========================================
-- TEST 3: SAVEPOINT and partial rollback
-- ==========================================

START TRANSACTION;

-- Transfer 1: Arun to Priya (Rs.1000)

UPDATE accounts
SET balance = balance - 1000
WHERE account_id = 101;

UPDATE accounts
SET balance = balance + 1000
WHERE account_id = 102;

-- Create a checkpoint

SAVEPOINT first_transfer;

-- Transfer 2: Kumar to Divya (Rs.2000)

UPDATE accounts
SET balance = balance - 2000
WHERE account_id = 103;

UPDATE accounts
SET balance = balance + 2000
WHERE account_id = 104;

-- Check balances after both transfers

SELECT account_id, account_holder, balance
FROM accounts;

-- Undo only the second transfer

ROLLBACK TO SAVEPOINT first_transfer;

-- Permanently save the first transfer

COMMIT;

-- Verify final balances

SELECT account_id, account_holder, balance
FROM accounts;

-- Verify partial rollback consistency

SELECT
    COUNT(*) AS total_accounts,
    SUM(balance) AS total_balance,
    CASE
        WHEN COUNT(*) = 4
             AND SUM(balance) = 35000
             AND MAX(CASE WHEN account_id = 101
                          THEN balance END) = 7000
             AND MAX(CASE WHEN account_id = 102
                          THEN balance END) = 8000
             AND MAX(CASE WHEN account_id = 103
                          THEN balance END) = 8000
             AND MAX(CASE WHEN account_id = 104
                          THEN balance END) = 12000
        THEN 'PASS'
        ELSE 'FAIL'
    END AS savepoint_status
FROM accounts;

-- ==========================================
-- Final bank database integrity verification
-- Execute after completing both session tests
-- ==========================================

USE hcl_day22_bank_db;

SELECT
    COUNT(*) AS total_accounts,
    SUM(balance) AS total_balance,
    SUM(CASE WHEN balance < 0 THEN 1 ELSE 0 END)
        AS negative_balances,
    CASE
        WHEN COUNT(*) = 4
        AND SUM(balance) = 35000
        AND MAX(CASE WHEN account_id = 101
                     THEN balance END) = 7000
        AND MAX(CASE WHEN account_id = 102
                     THEN balance END) = 8000
        AND MAX(CASE WHEN account_id = 103
                     THEN balance END) = 8000
        AND MAX(CASE WHEN account_id = 104
                     THEN balance END) = 12000
        THEN 'PASS'
        ELSE 'FAIL'
    END AS integrity_status
FROM accounts;