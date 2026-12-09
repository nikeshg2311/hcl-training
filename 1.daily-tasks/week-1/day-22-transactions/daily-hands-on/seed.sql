-- Day 22: Transactions
-- Bank Transfer Lab - Seed Data

USE hcl_day22_bank_db;

INSERT INTO accounts
    (account_id, account_holder, balance)
VALUES
    (101, 'Arun', 10000.00),
    (102, 'Priya', 5000.00),
    (103, 'Kumar', 8000.00),
    (104, 'Divya', 12000.00);

-- Verify account records

SELECT * FROM accounts;

-- Verify total bank balance

SELECT
    COUNT(*) AS total_accounts,
    SUM(balance) AS total_balance
FROM accounts;