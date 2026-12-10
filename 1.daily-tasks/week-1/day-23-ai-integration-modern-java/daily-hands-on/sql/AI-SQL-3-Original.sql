WITH category_order_totals AS (
    SELECT
        c.category_id,
        c.category_name,
        o.order_id,
        SUM(oi.quantity * oi.unit_price) AS order_total
    FROM hcl_day20_ecommerce_db.categories AS c
    JOIN hcl_day20_ecommerce_db.products AS p
        ON p.category_id = c.category_id
    JOIN hcl_day20_ecommerce_db.order_items AS oi
        ON oi.product_id = p.product_id
    JOIN hcl_day20_ecommerce_db.orders AS o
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