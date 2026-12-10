SELECT
    c.category_id,
    c.category_name,
    COUNT(DISTINCT o.order_id) AS total_orders,
    SUM(oi.quantity) AS total_quantity,
    SUM(oi.quantity * oi.unit_price) AS total_revenue
FROM hcl_day20_ecommerce_db.categories AS c
JOIN hcl_day20_ecommerce_db.products AS p
    ON p.category_id = c.category_id
JOIN hcl_day20_ecommerce_db.order_items AS oi
    ON oi.product_id = p.product_id
JOIN hcl_day20_ecommerce_db.orders AS o
    ON o.order_id = oi.order_id
WHERE o.status = 'COMPLETED'
GROUP BY c.category_id, c.category_name
ORDER BY total_revenue DESC, c.category_id ASC;