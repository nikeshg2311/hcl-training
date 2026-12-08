-- Day 21: E-commerce Constraint Testing
-- Negative tests: Expected to fail
-- Execute each INSERT individually.

USE hcl_day20_ecommerce_db;

-- =============================================
-- SECTION 1: New CHECK Constraint Tests
-- =============================================

-- Test 1: Blank customer name
-- Expected: Error 3819

INSERT INTO customers
(customer_id, customer_name, email, city)
VALUES
(9001, '', 'test9001@example.com', 'Coimbatore');


-- Test 2: Invalid customer email
-- Expected: Error 3819

INSERT INTO customers
(customer_id, customer_name, email, city)
VALUES
(9002, 'Test Customer', 'invalid-email', 'Chennai');


-- Test 3: Blank product name
-- Expected: Error 3819

INSERT INTO products
(product_id, product_name, category_id,
 supplier_id, price, stock)
VALUES
(9001, '', 1, NULL, 500.00, 10);


-- Test 4: Blank category name
-- Expected: Error 3819

INSERT INTO categories
(category_id, category_name)
VALUES
(9001, '');


-- Test 5: Blank supplier name
-- Expected: Error 3819

INSERT INTO suppliers
(supplier_id, supplier_name, city)
VALUES
(9001, '', 'Coimbatore');

-- =============================================
-- SECTION 2: Existing CHECK Constraint Tests
-- =============================================

-- Test 6: Zero order quantity
-- Expected: Error 3819

INSERT INTO order_items
(order_item_id, order_id, product_id,
 quantity, unit_price)
VALUES
(9001, 1, 12, 0, 500.00);


-- Test 7: Negative unit price
-- Expected: Error 3819

INSERT INTO order_items
(order_item_id, order_id, product_id,
 quantity, unit_price)
VALUES
(9002, 1, 12, 2, -500.00);


-- Test 8: Invalid order status
-- Expected: Error 3819

INSERT INTO orders
(order_id, customer_id, order_date, status)
VALUES
(9001, 1, '2026-12-08', 'INVALID');


-- Test 9: Negative product price
-- Expected: Error 3819

INSERT INTO products
(product_id, product_name, category_id,
 supplier_id, price, stock)
VALUES
(9001, 'Test Product', 1, NULL, -500.00, 10);


-- Test 10: Negative product stock
-- Expected: Error 3819

INSERT INTO products
(product_id, product_name, category_id,
 supplier_id, price, stock)
VALUES
(9002, 'Test Product', 1, NULL, 500.00, -10);

-- =============================================
-- SECTION 3: Other Constraint Tests
-- =============================================

-- Test 11: Duplicate PRIMARY KEY
-- Expected: Error 1062

INSERT INTO customers
(customer_id, customer_name, email, city)
VALUES
(1, 'Test Customer', 'test9003@example.com', 'Chennai');


-- Test 12: Duplicate UNIQUE email
-- Expected: Error 1062

INSERT INTO customers
(customer_id, customer_name, email, city)
SELECT
    9003, 'Test Customer', email, 'Chennai'
FROM customers
WHERE customer_id = 1;


-- Test 13: Duplicate UNIQUE category name
-- Expected: Error 1062

INSERT INTO categories
(category_id, category_name)
SELECT
    9001, category_name
FROM categories
WHERE category_id = 1;


-- Test 14: Duplicate composite UNIQUE key
-- Expected: Error 1062

INSERT INTO order_items
(order_item_id, order_id, product_id,
 quantity, unit_price)
SELECT
    9003, order_id, product_id, quantity, unit_price
FROM order_items
ORDER BY order_item_id
LIMIT 1;


-- Test 15: Invalid customer foreign key
-- Expected: Error 1452

INSERT INTO orders
(order_id, customer_id, order_date, status)
VALUES
(9001, 99999, '2026-12-08', 'PENDING');


-- Test 16: NOT NULL violation
-- Expected: Error 1048

INSERT INTO customers
(customer_id, customer_name, email, city)
VALUES
(9004, NULL, 'test9004@example.com', 'Chennai');

-- =============================================
-- SECTION 4: Remaining Foreign Key Tests
-- =============================================

-- Test 17: Nonexistent employee manager
-- Expected: Error 1452

INSERT INTO employees
(employee_id, employee_name, designation, manager_id)
VALUES
(9001, 'Test Employee', 'Developer', 99999);


-- Test 18: Nonexistent order
-- Expected: Error 1452

INSERT INTO order_items
(order_item_id, order_id, product_id,
 quantity, unit_price)
VALUES
(9001, 99999, 1, 2, 500.00);


-- Test 19: Nonexistent product
-- Expected: Error 1452

INSERT INTO order_items
(order_item_id, order_id, product_id,
 quantity, unit_price)
SELECT
    9002, MIN(order_id), 99999, 2, 500.00
FROM orders;


-- Test 20: Nonexistent category
-- Expected: Error 1452

INSERT INTO products
(product_id, product_name, category_id,
 supplier_id, price, stock)
VALUES
(9001, 'Test Product', 99999, NULL, 500.00, 10);


-- Test 21: Nonexistent supplier
-- Expected: Error 1452

INSERT INTO products
(product_id, product_name, category_id,
 supplier_id, price, stock)
VALUES
(9002, 'Test Product', 1, 99999, 500.00, 10);

-- =============================================
-- SECTION 5: DEFAULT Value Tests
-- =============================================

START TRANSACTION;

-- Test 22: Default order status
-- Intentionally omit the status column.

INSERT INTO orders
(order_id, customer_id, order_date)
VALUES
(9101, 1, '2026-12-08');


-- Test 23: Default product stock
-- Intentionally omit the stock column.

INSERT INTO products
(product_id, product_name, category_id,
 supplier_id, price)
VALUES
(9101, 'Default Test Product', 1, NULL, 500.00);


-- Verify both DEFAULT values

SELECT
    'Default order status' AS test_name,
    status AS actual_value,
    'PENDING' AS expected_value,
    CASE
        WHEN status = 'PENDING' THEN 'PASS'
        ELSE 'FAIL'
    END AS result
FROM orders
WHERE order_id = 9101

UNION ALL

SELECT
    'Default product stock',
    CAST(stock AS CHAR),
    '0',
    CASE
        WHEN stock = 0 THEN 'PASS'
        ELSE 'FAIL'
    END
FROM products
WHERE product_id = 9101;


-- Undo temporary inserts

ROLLBACK;


-- Verify temporary records are removed

SELECT
    (SELECT COUNT(*) FROM orders
     WHERE order_id = 9101) AS temporary_orders,

    (SELECT COUNT(*) FROM products
     WHERE product_id = 9101) AS temporary_products;

     -- =============================================
-- SECTION 6: Cascading Deletion Tests
-- =============================================

START TRANSACTION;

-- Test 24: ON DELETE CASCADE

-- Create a temporary order
INSERT INTO orders
(order_id, customer_id, order_date, status)
VALUES
(9201, 1, '2026-12-08', 'PENDING');

-- Create an order item for the temporary order
INSERT INTO order_items
(order_item_id, order_id, product_id,
 quantity, unit_price)
VALUES
(9201, 9201, 1, 2, 500.00);

-- Record the number of child records before deletion
SELECT COUNT(*) INTO @items_before
FROM order_items
WHERE order_id = 9201;

-- Delete the parent order
DELETE FROM orders
WHERE order_id = 9201;

-- Record the number of child records after deletion
SELECT COUNT(*) INTO @items_after
FROM order_items
WHERE order_id = 9201;


-- Test 25: ON DELETE SET NULL

-- Create a temporary supplier
INSERT INTO suppliers
(supplier_id, supplier_name, city)
VALUES
(9201, 'Temporary Supplier', 'Chennai');

-- Create a product linked to the supplier
INSERT INTO products
(product_id, product_name, category_id,
 supplier_id, price, stock)
VALUES
(9201, 'Temporary Product', 1,
 9201, 500.00, 10);

-- Delete the temporary supplier
DELETE FROM suppliers
WHERE supplier_id = 9201;


-- Verify both deletion rules

SELECT
    'CASCADE' AS test_name,
    CAST(@items_before AS CHAR) AS before_delete,
    CAST(@items_after AS CHAR) AS after_delete,
    CASE
        WHEN @items_before = 1
         AND @items_after = 0 THEN 'PASS'
        ELSE 'FAIL'
    END AS result

UNION ALL

SELECT
    'SET NULL',
    '9201',
    COALESCE(CAST(supplier_id AS CHAR), 'NULL'),
    CASE
        WHEN supplier_id IS NULL THEN 'PASS'
        ELSE 'FAIL'
    END
FROM products
WHERE product_id = 9201;


-- Undo all temporary changes
ROLLBACK;


-- Verify temporary records are removed

SELECT
    (SELECT COUNT(*) FROM orders
     WHERE order_id = 9201) AS temp_orders,

    (SELECT COUNT(*) FROM order_items
     WHERE order_item_id = 9201) AS temp_items,

    (SELECT COUNT(*) FROM suppliers
     WHERE supplier_id = 9201) AS temp_suppliers,

    (SELECT COUNT(*) FROM products
     WHERE product_id = 9201) AS temp_products;

     -- =============================================
-- SECTION 7: RESTRICT Deletion Test
-- =============================================

-- Test 26: ON DELETE RESTRICT

START TRANSACTION;

-- Create a temporary customer

INSERT INTO customers
(customer_id, customer_name, email, city)
VALUES
(9301, 'Temporary Customer',
 'test9301@example.com', 'Chennai');


-- Create an order for the temporary customer

INSERT INTO orders
(order_id, customer_id, order_date, status)
VALUES
(9301, 9301, '2026-12-08', 'PENDING');


-- Attempt to delete the customer
-- Expected: Error 1451

DELETE FROM customers
WHERE customer_id = 9301;


-- Verify that both records still exist

SELECT
    (SELECT COUNT(*) FROM customers
     WHERE customer_id = 9301) AS customer_exists,

    (SELECT COUNT(*) FROM orders
     WHERE order_id = 9301) AS order_exists;


-- Undo temporary changes

ROLLBACK;


-- Verify cleanup

SELECT
    (SELECT COUNT(*) FROM customers
     WHERE customer_id = 9301) AS temp_customers,

    (SELECT COUNT(*) FROM orders
     WHERE order_id = 9301) AS temp_orders;