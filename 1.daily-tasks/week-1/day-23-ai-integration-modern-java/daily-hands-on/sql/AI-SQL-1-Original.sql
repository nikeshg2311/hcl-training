SELECT c.customer_id, c.customer_name, c.city
FROM hcl_day20_ecommerce_db.customers AS c
WHERE NOT EXISTS (
    SELECT 1
    FROM hcl_day20_ecommerce_db.orders AS o
    WHERE o.customer_id = c.customer_id
)
ORDER BY c.customer_id ASC;