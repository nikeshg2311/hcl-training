-- Day 20: Joins and Aggregations
-- E-commerce Sample Data

USE hcl_day20_ecommerce_db;

START TRANSACTION;


-- 1. Insert Customers

INSERT INTO customers
(customer_id, customer_name, email, city)
VALUES
(1, 'Arun', 'arun@example.com', 'Chennai'),
(2, 'Priya', 'priya@example.com', 'Coimbatore'),
(3, 'Karthik', 'karthik@example.com', 'Bangalore'),
(4, 'Divya', 'divya@example.com', 'Madurai'),
(5, 'Rahul', 'rahul@example.com', 'Hyderabad'),
(6, 'Sneha', 'sneha@example.com', 'Chennai'),
(7, 'Vijay', 'vijay@example.com', 'Mumbai'),
(8, 'Meena', 'meena@example.com', 'Coimbatore'),
(9, 'Ajay', 'ajay@example.com', 'Salem'),
(10, 'Kavya', 'kavya@example.com', 'Trichy');


-- 2. Insert Categories

INSERT INTO categories
(category_id, category_name)
VALUES
(1, 'Electronics'),
(2, 'Clothing'),
(3, 'Books'),
(4, 'Home Appliances'),
(5, 'Sports');


-- 3. Insert Suppliers

INSERT INTO suppliers
(supplier_id, supplier_name, city)
VALUES
(1, 'Tech Solutions', 'Chennai'),
(2, 'Fashion Hub', 'Mumbai'),
(3, 'Book World', 'Bangalore'),
(4, 'Home Essentials', 'Coimbatore'),
(5, 'Sports Zone', 'Delhi'),
(6, 'Global Traders', 'Hyderabad');


-- 4. Insert Products

INSERT INTO products
(product_id, product_name, category_id,
 supplier_id, price, stock)
VALUES
(1, 'Laptop', 1, 1, 55000, 20),
(2, 'Smartphone', 1, 1, 20000, 35),
(3, 'Headphones', 1, 1, 1500, 50),
(4, 'T-Shirt', 2, 2, 800, 100),
(5, 'Jeans', 2, 2, 1800, 60),
(6, 'Java Programming Book', 3, 3, 700, 40),
(7, 'SQL Fundamentals Book', 3, 3, 600, 45),
(8, 'Mixer Grinder', 4, 4, 3500, 25),
(9, 'Electric Kettle', 4, 4, 1200, 30),
(10, 'Football', 5, 5, 900, 40),
(11, 'Cricket Bat', 5, 5, 2500, 20),
(12, 'Smart Watch', 1, NULL, 4500, 15);


-- 5. Insert Orders

INSERT INTO orders
(order_id, customer_id, order_date, status)
VALUES
(101, 1, '2026-11-01', 'COMPLETED'),
(102, 2, '2026-11-02', 'COMPLETED'),
(103, 3, '2026-11-03', 'COMPLETED'),
(104, 1, '2026-11-05', 'COMPLETED'),
(105, 4, '2026-11-06', 'COMPLETED'),
(106, 5, '2026-11-08', 'COMPLETED'),
(107, 6, '2026-11-10', 'COMPLETED'),
(108, 7, '2026-11-12', 'COMPLETED'),
(109, 8, '2026-11-14', 'COMPLETED'),
(110, 2, '2026-11-16', 'COMPLETED'),
(111, 3, '2026-11-18', 'COMPLETED'),
(112, 4, '2026-11-20', 'COMPLETED'),
(113, 5, '2026-11-22', 'PENDING'),
(114, 6, '2026-11-24', 'CANCELLED'),
(115, 1, '2026-11-26', 'COMPLETED');


-- 6. Insert Order Items

INSERT INTO order_items
(order_item_id, order_id, product_id,
 quantity, unit_price)
VALUES
(1, 101, 1, 1, 55000),
(2, 101, 3, 2, 1500),
(3, 102, 4, 3, 800),
(4, 102, 5, 1, 1800),
(5, 103, 6, 2, 700),
(6, 103, 7, 1, 600),
(7, 104, 2, 1, 20000),
(8, 104, 3, 1, 1500),
(9, 105, 8, 1, 3500),
(10, 105, 9, 2, 1200),
(11, 106, 10, 2, 900),
(12, 106, 11, 1, 2500),
(13, 107, 4, 2, 800),
(14, 107, 6, 1, 700),
(15, 108, 2, 1, 20000),
(16, 108, 7, 2, 600),
(17, 109, 9, 1, 1200),
(18, 110, 5, 2, 1800),
(19, 110, 4, 1, 800),
(20, 111, 6, 3, 700),
(21, 112, 8, 2, 3500),
(22, 113, 1, 1, 55000),
(23, 114, 2, 1, 20000),
(24, 115, 3, 2, 1500),
(25, 115, 10, 1, 900);


-- 7. Insert Employees
-- Insert the top-level manager first

INSERT INTO employees
(employee_id, employee_name, designation, manager_id)
VALUES
(1, 'Ravi', 'General Manager', NULL);


-- Insert department managers

INSERT INTO employees
(employee_id, employee_name, designation, manager_id)
VALUES
(2, 'Suresh', 'Sales Manager', 1),
(3, 'Anitha', 'Operations Manager', 1),
(4, 'Deepak', 'Finance Manager', 1);


-- Insert employees reporting to managers

INSERT INTO employees
(employee_id, employee_name, designation, manager_id)
VALUES
(5, 'Manoj', 'Sales Executive', 2),
(6, 'Pooja', 'Sales Executive', 2),
(7, 'Akash', 'Operations Executive', 3),
(8, 'Nandhini', 'Accountant', 4);


COMMIT;