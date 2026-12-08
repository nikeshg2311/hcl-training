-- Day 21: Views, Indexing and Constraints
-- Daily Hands-on: Composite Indexing

USE hcl_day20_ecommerce_db;

-- Step 1: Examine existing indexes
SHOW INDEX FROM orders;

-- Step 2: EXPLAIN before creating the index
EXPLAIN
SELECT *
FROM orders
WHERE status = 'COMPLETED'
AND order_date BETWEEN '2026-01-01' AND '2026-12-31';

-- Step 3: Create composite index
CREATE INDEX idx_orders_status_date
ON orders(status, order_date);

-- Step 4: EXPLAIN after creating the index
EXPLAIN
SELECT *
FROM orders
WHERE status = 'COMPLETED'
AND order_date BETWEEN '2026-01-01' AND '2026-12-31';

-- Step 5: Verify the newly created index
SHOW INDEX FROM orders;

-- Step 6: Demonstrate selective index usage

EXPLAIN
SELECT *
FROM orders
WHERE status = 'PENDING'
AND order_date BETWEEN '2026-01-01' AND '2026-12-31';