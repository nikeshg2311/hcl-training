USE hcl_day20_ecommerce_db;

-- REPORT 1: Customers without orders
-- Original AI-generated query

SELECT c.customer_id, c.customer_name, c.city
FROM customers AS c
WHERE NOT EXISTS (
    SELECT 1
    FROM orders AS o
    WHERE o.customer_id = c.customer_id
)
ORDER BY c.customer_id ASC;


-- Independent verification using LEFT JOIN

SELECT
    c.customer_id,
    c.customer_name,
    c.city,
    COUNT(o.order_id) AS total_orders
FROM customers c
LEFT JOIN orders o
    ON c.customer_id = o.customer_id
GROUP BY
    c.customer_id,
    c.customer_name,
    c.city
HAVING COUNT(o.order_id) = 0
ORDER BY c.customer_id;


-- Automated validation against known results

WITH ai_result AS (
    SELECT c.customer_id, c.customer_name
    FROM customers c
    WHERE NOT EXISTS (
        SELECT 1
        FROM orders o
        WHERE o.customer_id = c.customer_id
    )
)

SELECT
    2 AS expected_count,
    COUNT(*) AS actual_count,
    COUNT(DISTINCT customer_id) AS unique_customers,

    GROUP_CONCAT(
        customer_name ORDER BY customer_name
        SEPARATOR ', '
    ) AS actual_customers,

    CASE
        WHEN COUNT(*) = 2
        AND COUNT(DISTINCT customer_id) = 2
        AND SUM(customer_name = 'Ajay') = 1
        AND SUM(customer_name = 'Kavya') = 1
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_status

FROM ai_result;

-- ==========================================
-- REPORT 2: Category-wise completed revenue
-- ==========================================

USE hcl_day20_ecommerce_db;

-- Original AI-generated query

SELECT
    c.category_id,
    c.category_name,
    COUNT(DISTINCT o.order_id) AS total_orders,
    SUM(oi.quantity) AS total_quantity,
    SUM(oi.quantity * oi.unit_price) AS total_revenue
FROM categories AS c
JOIN products AS p
    ON p.category_id = c.category_id
JOIN order_items AS oi
    ON oi.product_id = p.product_id
JOIN orders AS o
    ON o.order_id = oi.order_id
WHERE o.status = 'COMPLETED'
GROUP BY c.category_id, c.category_name
ORDER BY total_revenue DESC, c.category_id ASC;


-- Validation 1: Compare each category
-- against previously verified expected results

WITH ai_result AS (
    SELECT
        c.category_name,
        COUNT(DISTINCT o.order_id) AS total_orders,
        SUM(oi.quantity) AS total_quantity,
        SUM(oi.quantity * oi.unit_price) AS total_revenue
    FROM categories c
    JOIN products p
        ON p.category_id = c.category_id
    JOIN order_items oi
        ON oi.product_id = p.product_id
    JOIN orders o
        ON o.order_id = oi.order_id
    WHERE o.status = 'COMPLETED'
    GROUP BY c.category_id, c.category_name
),

expected_result AS (
    SELECT 'Electronics' AS category_name,
           4 AS expected_orders,
           8 AS expected_quantity,
           102500.00 AS expected_revenue

    UNION ALL
    SELECT 'Home Appliances', 3, 6, 14100.00

    UNION ALL
    SELECT 'Clothing', 3, 9, 10200.00

    UNION ALL
    SELECT 'Books', 4, 9, 6000.00

    UNION ALL
    SELECT 'Sports', 2, 4, 5200.00
)

SELECT
    e.category_name,
    e.expected_orders,
    a.total_orders AS actual_orders,
    e.expected_quantity,
    a.total_quantity AS actual_quantity,
    e.expected_revenue,
    a.total_revenue AS actual_revenue,

    CASE
        WHEN e.expected_orders = a.total_orders
        AND e.expected_quantity = a.total_quantity
        AND e.expected_revenue = a.total_revenue
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_status

FROM expected_result e
LEFT JOIN ai_result a
    ON e.category_name = a.category_name
ORDER BY e.expected_revenue DESC;


-- Validation 2: Independent base-table totals

SELECT
    COUNT(DISTINCT o.order_id) AS completed_orders,
    COUNT(oi.order_item_id) AS completed_order_items,
    SUM(oi.quantity) AS total_quantity,
    SUM(oi.quantity * oi.unit_price) AS total_revenue
FROM orders o
JOIN order_items oi
    ON o.order_id = oi.order_id
WHERE o.status = 'COMPLETED';


-- Validation 3: Consolidated validation

WITH ai_result AS (
    SELECT
        c.category_id,
        COUNT(DISTINCT o.order_id) AS total_orders,
        SUM(oi.quantity) AS total_quantity,
        SUM(oi.quantity * oi.unit_price) AS total_revenue
    FROM categories c
    JOIN products p
        ON p.category_id = c.category_id
    JOIN order_items oi
        ON oi.product_id = p.product_id
    JOIN orders o
        ON o.order_id = oi.order_id
    WHERE o.status = 'COMPLETED'
    GROUP BY c.category_id
)

SELECT
    COUNT(*) AS category_count,
    COUNT(DISTINCT category_id) AS unique_categories,
    SUM(total_orders) AS category_order_count,
    SUM(total_quantity) AS total_quantity,
    SUM(total_revenue) AS total_revenue,

    CASE
        WHEN COUNT(*) = 5
        AND COUNT(DISTINCT category_id) = 5
        AND SUM(total_orders) = 16
        AND SUM(total_quantity) = 36
        AND SUM(total_revenue) = 138000.00
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_status

FROM ai_result;

-- ==========================================
-- REPORT 3: Average completed order value
-- ==========================================

USE hcl_day20_ecommerce_db;

-- Original AI-generated query

WITH category_order_totals AS (
    SELECT
        c.category_id,
        c.category_name,
        o.order_id,
        SUM(oi.quantity * oi.unit_price) AS order_total
    FROM categories AS c
    JOIN products AS p
        ON p.category_id = c.category_id
    JOIN order_items AS oi
        ON oi.product_id = p.product_id
    JOIN orders AS o
        ON o.order_id = oi.order_id
    WHERE o.status = 'COMPLETED'
    GROUP BY c.category_id, c.category_name, o.order_id
)
SELECT
    category_id,
    category_name,
    COUNT(*) AS total_orders,
    ROUND(AVG(order_total), 2) AS average_order_value
FROM category_order_totals
GROUP BY category_id, category_name
HAVING AVG(order_total) > 3000
ORDER BY AVG(order_total) DESC, category_id ASC;


-- Validation 1: Independent calculation
-- Revenue divided by distinct order count

SELECT
    c.category_id,
    c.category_name,
    COUNT(DISTINCT o.order_id) AS total_orders,
    SUM(oi.quantity * oi.unit_price) AS total_revenue,

    ROUND(
        SUM(oi.quantity * oi.unit_price) /
        COUNT(DISTINCT o.order_id), 2
    ) AS average_order_value,

    CASE
        WHEN SUM(oi.quantity * oi.unit_price) /
             COUNT(DISTINCT o.order_id) > 3000
        THEN 'QUALIFIED'
        ELSE 'NOT QUALIFIED'
    END AS qualification_status

FROM categories c
JOIN products p
    ON p.category_id = c.category_id
JOIN order_items oi
    ON oi.product_id = p.product_id
JOIN orders o
    ON o.order_id = oi.order_id
WHERE o.status = 'COMPLETED'
GROUP BY c.category_id, c.category_name
ORDER BY average_order_value DESC;


-- Validation 2: Compare expected and actual results

WITH category_order_totals AS (
    SELECT
        c.category_id,
        c.category_name,
        o.order_id,
        SUM(oi.quantity * oi.unit_price) AS order_total
    FROM categories c
    JOIN products p
        ON p.category_id = c.category_id
    JOIN order_items oi
        ON oi.product_id = p.product_id
    JOIN orders o
        ON o.order_id = oi.order_id
    WHERE o.status = 'COMPLETED'
    GROUP BY c.category_id, c.category_name, o.order_id
),

ai_result AS (
    SELECT
        category_id,
        category_name,
        COUNT(*) AS total_orders,
        ROUND(AVG(order_total), 2) AS average_order_value
    FROM category_order_totals
    GROUP BY category_id, category_name
    HAVING AVG(order_total) > 3000
),

expected_result AS (
    SELECT
        1 AS category_id,
        'Electronics' AS category_name,
        4 AS expected_orders,
        25625.00 AS expected_average

    UNION ALL
    SELECT 4, 'Home Appliances', 3, 4700.00

    UNION ALL
    SELECT 2, 'Clothing', 3, 3400.00
)

SELECT
    e.category_name,
    e.expected_orders,
    a.total_orders AS actual_orders,
    e.expected_average,
    a.average_order_value AS actual_average,

    CASE
        WHEN e.category_name = a.category_name
        AND e.expected_orders = a.total_orders
        AND e.expected_average = a.average_order_value
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_status

FROM expected_result e
LEFT JOIN ai_result a
    ON e.category_id = a.category_id
ORDER BY e.expected_average DESC;


-- Validation 3: Consolidated validation

WITH category_order_totals AS (
    SELECT
        c.category_id,
        c.category_name,
        o.order_id,
        SUM(oi.quantity * oi.unit_price) AS order_total
    FROM categories c
    JOIN products p
        ON p.category_id = c.category_id
    JOIN order_items oi
        ON oi.product_id = p.product_id
    JOIN orders o
        ON o.order_id = oi.order_id
    WHERE o.status = 'COMPLETED'
    GROUP BY c.category_id, c.category_name, o.order_id
),

ai_result AS (
    SELECT
        category_id,
        category_name,
        COUNT(*) AS total_orders,
        AVG(order_total) AS average_order_value
    FROM category_order_totals
    GROUP BY category_id, category_name
    HAVING AVG(order_total) > 3000
)

SELECT
    3 AS expected_categories,
    COUNT(*) AS actual_categories,
    COUNT(DISTINCT category_id) AS unique_categories,
    SUM(total_orders) AS category_order_count,

    SUM(
        CASE
            WHEN average_order_value <= 3000 THEN 1
            ELSE 0
        END
    ) AS threshold_violations,

    GROUP_CONCAT(
        category_name
        ORDER BY average_order_value DESC
        SEPARATOR ', '
    ) AS qualifying_categories,

    CASE
        WHEN COUNT(*) = 3
        AND COUNT(DISTINCT category_id) = 3
        AND SUM(total_orders) = 10
        AND MIN(average_order_value) > 3000
        AND SUM(category_id = 1
                AND total_orders = 4
                AND ROUND(average_order_value, 2) = 25625.00) = 1
        AND SUM(category_id = 4
                AND total_orders = 3
                AND ROUND(average_order_value, 2) = 4700.00) = 1
        AND SUM(category_id = 2
                AND total_orders = 3
                AND ROUND(average_order_value, 2) = 3400.00) = 1
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_status

FROM ai_result;