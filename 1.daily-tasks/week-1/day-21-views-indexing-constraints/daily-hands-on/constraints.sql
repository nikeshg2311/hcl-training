-- Day 21: Views, Indexing and Constraints
-- Daily Hands-on: E-commerce Database
-- Prerequisite: Day 20 schema and seed data
-- Execute this migration only once.

USE hcl_day20_ecommerce_db;

-- =============================================
-- SECTION 1: Additional CHECK Constraints
-- =============================================

-- Prevent blank customer names
ALTER TABLE customers
ADD CONSTRAINT chk_customer_name_not_blank
CHECK (TRIM(customer_name) <> '');

-- Validate basic customer email format
ALTER TABLE customers
ADD CONSTRAINT chk_customer_email_format
CHECK (email LIKE '%_@_%._%');

-- Prevent blank product names
ALTER TABLE products
ADD CONSTRAINT chk_product_name_not_blank
CHECK (TRIM(product_name) <> '');

-- Prevent blank category names
ALTER TABLE categories
ADD CONSTRAINT chk_category_name_not_blank
CHECK (TRIM(category_name) <> '');

-- Prevent blank supplier names
ALTER TABLE suppliers
ADD CONSTRAINT chk_supplier_name_not_blank
CHECK (TRIM(supplier_name) <> '');


-- =============================================
-- SECTION 2: Foreign Key Cascading Rules
-- =============================================

-- CASCADE:
-- Deleting an order deletes its order items.

ALTER TABLE order_items
DROP FOREIGN KEY order_items_ibfk_1,
ADD CONSTRAINT fk_order_items_order_cascade
FOREIGN KEY (order_id)
REFERENCES orders(order_id)
ON DELETE CASCADE
ON UPDATE NO ACTION;


-- SET NULL:
-- Deleting a supplier retains its products.

ALTER TABLE products
DROP FOREIGN KEY products_ibfk_2,
ADD CONSTRAINT fk_products_supplier_set_null
FOREIGN KEY (supplier_id)
REFERENCES suppliers(supplier_id)
ON DELETE SET NULL
ON UPDATE NO ACTION;


-- RESTRICT:
-- Prevent deleting customers with existing orders.

ALTER TABLE orders
DROP FOREIGN KEY orders_ibfk_1,
ADD CONSTRAINT fk_orders_customer_restrict
FOREIGN KEY (customer_id)
REFERENCES customers(customer_id)
ON DELETE RESTRICT
ON UPDATE NO ACTION;


-- =============================================
-- SECTION 3: Verify CHECK Constraints
-- =============================================

SELECT
    tc.TABLE_NAME,
    tc.CONSTRAINT_NAME,
    cc.CHECK_CLAUSE
FROM information_schema.TABLE_CONSTRAINTS tc
JOIN information_schema.CHECK_CONSTRAINTS cc
    ON tc.CONSTRAINT_SCHEMA = cc.CONSTRAINT_SCHEMA
    AND tc.CONSTRAINT_NAME = cc.CONSTRAINT_NAME
WHERE tc.TABLE_SCHEMA = 'hcl_day20_ecommerce_db'
    AND tc.CONSTRAINT_TYPE = 'CHECK'
ORDER BY tc.TABLE_NAME, tc.CONSTRAINT_NAME;


-- =============================================
-- SECTION 4: Verify Foreign Key Rules
-- =============================================

SELECT
    TABLE_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    DELETE_RULE,
    UPDATE_RULE
FROM information_schema.REFERENTIAL_CONSTRAINTS
WHERE CONSTRAINT_SCHEMA = 'hcl_day20_ecommerce_db'
ORDER BY TABLE_NAME, CONSTRAINT_NAME;


-- =============================================
-- SECTION 5: Verify Existing Data Counts
-- =============================================

SELECT 'categories' AS table_name,
       COUNT(*) AS total_records FROM categories
UNION ALL
SELECT 'customers', COUNT(*) FROM customers
UNION ALL
SELECT 'employees', COUNT(*) FROM employees
UNION ALL
SELECT 'order_items', COUNT(*) FROM order_items
UNION ALL
SELECT 'orders', COUNT(*) FROM orders
UNION ALL
SELECT 'products', COUNT(*) FROM products
UNION ALL
SELECT 'suppliers', COUNT(*) FROM suppliers;