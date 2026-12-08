-- Day 21: Views, Indexing and Constraints
-- Daily Hands-on: Reporting View

USE hcl_day20_ecommerce_db;

-- Create category-wise sales reporting view

CREATE OR REPLACE VIEW vw_category_sales AS
SELECT
    c.category_id,
    c.category_name,
    COUNT(DISTINCT o.order_id) AS total_orders,
    SUM(oi.quantity) AS total_quantity,
    SUM(oi.quantity * oi.unit_price) AS total_revenue
FROM categories c
JOIN products p
    ON c.category_id = p.category_id
JOIN order_items oi
    ON p.product_id = oi.product_id
JOIN orders o
    ON oi.order_id = o.order_id
WHERE o.status = 'COMPLETED'
GROUP BY c.category_id, c.category_name;

-- Retrieve the sales report

SELECT *
FROM vw_category_sales
ORDER BY total_revenue DESC;

-- Verify total revenue

SELECT
    SUM(total_revenue) AS view_revenue,
    138000.00 AS expected_revenue,
    CASE
        WHEN SUM(total_revenue) = 138000.00
        THEN 'PASS'
        ELSE 'FAIL'
    END AS result
FROM vw_category_sales;

-- Verify view creation

SHOW FULL TABLES
WHERE Table_type = 'VIEW';