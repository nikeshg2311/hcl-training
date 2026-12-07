-- Day 19: CRUD Operations
-- Daily Hands-on: Filtering and Sorting Queries

USE hcl_day19_employee_db;

-- Q1. Display all employees

SELECT *
FROM employees;


-- Q2. Display employees earning more than 50000

SELECT employee_id, employee_name, salary
FROM employees
WHERE salary > 50000;


-- Q3. Display employees earning between 40000 and 60000

SELECT employee_id, employee_name, salary
FROM employees
WHERE salary BETWEEN 40000 AND 60000;


-- Q4. Display employees whose names start with A

SELECT employee_id, employee_name
FROM employees
WHERE employee_name LIKE 'A%';


-- Q5. Display employees belonging to IT, HR or Finance

SELECT employee_id, employee_name, department_id
FROM employees
WHERE department_id IN (1, 2, 3);


-- Q6. Display employees without an assigned department

SELECT employee_id, employee_name, department_id
FROM employees
WHERE department_id IS NULL;


-- Q7. Display inactive employees

SELECT employee_id, employee_name, is_active
FROM employees
WHERE is_active = FALSE;


-- Q8. Display employees hired on or after January 1, 2024

SELECT employee_id, employee_name, hire_date
FROM employees
WHERE hire_date >= '2024-01-01';


-- Q9. Display active IT employees earning more than 50000

SELECT employee_id, employee_name, salary, department_id
FROM employees
WHERE department_id = 1
AND salary > 50000
AND is_active = TRUE;


-- Q10. Sort employees by salary in ascending order

SELECT employee_id, employee_name, salary
FROM employees
ORDER BY salary ASC;


-- Q11. Display the top 5 highest-paid employees

SELECT employee_id, employee_name, salary
FROM employees
ORDER BY salary DESC, employee_id ASC
LIMIT 5;


-- Q12. Display employees whose names contain the letter a,
-- sorted alphabetically

SELECT employee_id, employee_name
FROM employees
WHERE employee_name LIKE '%a%'
ORDER BY employee_name ASC;

-- ============================================
-- PART 2: CRUD Operations and Transactions
-- ============================================

-- Q13. Insert a temporary employee and commit

START TRANSACTION;

INSERT INTO employees
(employee_id, employee_name, email, salary,
 hire_date, job_title, department_id, is_active)
VALUES
(131, 'Test Employee', 'test@example.com',
 35000, '2026-12-07', 'Trainee', 1, TRUE);

COMMIT;

SELECT *
FROM employees
WHERE employee_id = 131;


-- Q14. Safe salary update using ROLLBACK

START TRANSACTION;

-- Check original salary

SELECT employee_id, employee_name, salary
FROM employees
WHERE employee_id = 101;

-- Update salary temporarily

UPDATE employees
SET salary = 50000
WHERE employee_id = 101;

-- Verify updated salary

SELECT employee_id, employee_name, salary
FROM employees
WHERE employee_id = 101;

-- Undo the salary update

ROLLBACK;

-- Verify restored salary

SELECT employee_id, employee_name, salary
FROM employees
WHERE employee_id = 101;


-- Q15. Delete the temporary employee and commit

START TRANSACTION;

DELETE FROM employees
WHERE employee_id = 131;

COMMIT;

-- Verify employee deletion

SELECT *
FROM employees
WHERE employee_id = 131;


-- Q16. Verify final employee count

SELECT COUNT(*) AS total_employees
FROM employees;