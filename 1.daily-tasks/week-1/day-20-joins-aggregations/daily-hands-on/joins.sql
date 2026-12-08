-- Day 20: Joins and Aggregations
-- E-commerce Reporting Queries

USE hcl_day20_ecommerce_db;


-- Q1: Display customers along with their orders

SELECT
    c.customer_id,
    c.customer_name,
    o.order_id,
    o.order_date,
    o.status
FROM customers c
INNER JOIN orders o
    ON c.customer_id = o.customer_id
ORDER BY o.order_id;

-- Q2: Find customers who have never placed an order

SELECT
    c.customer_id,
    c.customer_name,
    c.city
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;

-- Q3: Calculate total orders per customer

SELECT
    c.customer_id,
    c.customer_name,
    COUNT(o.order_id) AS total_orders
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
GROUP BY
    c.customer_id,
    c.customer_name
ORDER BY total_orders DESC, c.customer_id;

-- Q4: Calculate total revenue per category
-- Only completed orders are considered

SELECT
    c.category_id,
    c.category_name,
    SUM(oi.quantity * oi.unit_price) AS total_revenue
FROM categories c
INNER JOIN products p
    ON c.category_id = p.category_id
INNER JOIN order_items oi
    ON p.product_id = oi.product_id
INNER JOIN orders o
    ON oi.order_id = o.order_id
WHERE o.status = 'COMPLETED'
GROUP BY
    c.category_id,
    c.category_name
ORDER BY total_revenue DESC;

-- Q5: Categories with average order value above 3000

SELECT
    category_id,
    category_name,
    COUNT(*) AS total_orders,
    ROUND(AVG(category_order_value), 2)
        AS average_order_value
FROM (
    SELECT
        c.category_id,
        c.category_name,
        o.order_id,
        SUM(oi.quantity * oi.unit_price)
            AS category_order_value
    FROM categories c
    INNER JOIN products p
        ON c.category_id = p.category_id
    INNER JOIN order_items oi
        ON p.product_id = oi.product_id
    INNER JOIN orders o
        ON oi.order_id = o.order_id
    WHERE o.status = 'COMPLETED'
    GROUP BY
        c.category_id,
        c.category_name,
        o.order_id
) AS category_orders
GROUP BY
    category_id,
    category_name
HAVING AVG(category_order_value) > 3000
ORDER BY average_order_value DESC;

-- Q6: Calculate total quantity sold per product
-- Consider only completed orders

SELECT
    p.product_id,
    p.product_name,
    SUM(
        CASE
            WHEN o.status = 'COMPLETED'
            THEN oi.quantity
            ELSE 0
        END
    ) AS total_quantity_sold
FROM products p
LEFT JOIN order_items oi
    ON p.product_id = oi.product_id
LEFT JOIN orders o
    ON oi.order_id = o.order_id
GROUP BY
    p.product_id,
    p.product_name
ORDER BY total_quantity_sold DESC, p.product_id;

-- Q7: Find products that have never been ordered

SELECT
    p.product_id,
    p.product_name,
    p.price,
    p.stock
FROM products p
LEFT JOIN order_items oi
    ON p.product_id = oi.product_id
WHERE oi.order_item_id IS NULL
ORDER BY p.product_id;

-- Q8: Display employee-manager pairs using SELF JOIN

SELECT
    e.employee_id,
    e.employee_name,
    e.designation,
    m.employee_name AS manager_name
FROM employees e
INNER JOIN employees m
    ON e.manager_id = m.employee_id
ORDER BY e.employee_id;

-- Q9: Display all suppliers and their products

SELECT
    s.supplier_id,
    s.supplier_name,
    p.product_id,
    p.product_name
FROM products p
RIGHT JOIN suppliers s
    ON p.supplier_id = s.supplier_id
ORDER BY s.supplier_id, p.product_id;

-- Q10: FULL OUTER JOIN emulation using UNION

SELECT
    p.product_id,
    p.product_name,
    s.supplier_id,
    s.supplier_name
FROM products p
LEFT JOIN suppliers s
    ON p.supplier_id = s.supplier_id

UNION

SELECT
    p.product_id,
    p.product_name,
    s.supplier_id,
    s.supplier_name
FROM products p
RIGHT JOIN suppliers s
    ON p.supplier_id = s.supplier_id

ORDER BY product_id, supplier_id;

-- ==========================================
-- Validation: Row Counts and JOIN Accuracy
-- ==========================================


-- V1: Demonstrate JOIN row multiplication

SELECT
    (SELECT COUNT(*) FROM orders)
        AS original_orders,

    COUNT(o.order_id)
        AS joined_rows,

    COUNT(DISTINCT o.order_id)
        AS unique_orders

FROM orders o
INNER JOIN order_items oi
    ON o.order_id = oi.order_id;


-- V2: Verify completed-order revenue

SELECT
    COUNT(DISTINCT o.order_id)
        AS completed_orders,

    COUNT(oi.order_item_id)
        AS completed_order_items,

    SUM(oi.quantity)
        AS total_quantity_sold,

    SUM(oi.quantity * oi.unit_price)
        AS total_revenue

FROM orders o
INNER JOIN order_items oi
    ON o.order_id = oi.order_id
WHERE o.status = 'COMPLETED';


-- V3: Verify category revenue without inflation

SELECT
    SUM(category_revenue) AS total_category_revenue,

    (
        SELECT SUM(oi.quantity * oi.unit_price)
        FROM order_items oi
        INNER JOIN orders o
            ON oi.order_id = o.order_id
        WHERE o.status = 'COMPLETED'
    ) AS original_revenue,

    CASE
        WHEN SUM(category_revenue) = (
            SELECT SUM(oi.quantity * oi.unit_price)
            FROM order_items oi
            INNER JOIN orders o
                ON oi.order_id = o.order_id
            WHERE o.status = 'COMPLETED'
        )
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_status

FROM (
    SELECT
        c.category_id,
        SUM(oi.quantity * oi.unit_price)
            AS category_revenue
    FROM categories c
    INNER JOIN products p
        ON c.category_id = p.category_id
    INNER JOIN order_items oi
        ON p.product_id = oi.product_id
    INNER JOIN orders o
        ON oi.order_id = o.order_id
    WHERE o.status = 'COMPLETED'
    GROUP BY c.category_id
) AS category_totals;


-- V4: Validate FULL OUTER JOIN result

SELECT
    COUNT(*) AS total_rows,

    COUNT(DISTINCT product_id)
        AS unique_products,

    COUNT(DISTINCT supplier_id)
        AS unique_suppliers,

    SUM(
        CASE
            WHEN supplier_id IS NULL
            THEN 1 ELSE 0
        END
    ) AS products_without_supplier,

    SUM(
        CASE
            WHEN product_id IS NULL
            THEN 1 ELSE 0
        END
    ) AS suppliers_without_products

FROM (
    SELECT
        p.product_id,
        s.supplier_id
    FROM products p
    LEFT JOIN suppliers s
        ON p.supplier_id = s.supplier_id

    UNION

    SELECT
        p.product_id,
        s.supplier_id
    FROM products p
    RIGHT JOIN suppliers s
        ON p.supplier_id = s.supplier_id
) AS full_join_result;