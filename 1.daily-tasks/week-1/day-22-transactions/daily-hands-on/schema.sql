-- Day 22: Transactions
-- Bank Transfer Lab - Database Schema

CREATE DATABASE IF NOT EXISTS hcl_day22_bank_db;

USE hcl_day22_bank_db;

CREATE TABLE accounts (
    account_id INT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_account_balance
        CHECK (balance >= 0)
) ENGINE = InnoDB;