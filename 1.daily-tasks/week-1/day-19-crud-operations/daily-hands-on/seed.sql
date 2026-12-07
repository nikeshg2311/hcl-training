-- Day 19: CRUD Operations
-- Daily Hands-on: Sample Data

USE hcl_day19_employee_db;

START TRANSACTION;

-- Insert 5 Departments

INSERT INTO departments
(department_id, department_name, location)
VALUES
(1, 'IT', 'Chennai'),
(2, 'HR', 'Coimbatore'),
(3, 'Finance', 'Bangalore'),
(4, 'Marketing', 'Hyderabad'),
(5, 'Operations', 'Mumbai');

-- Insert 30 Employees

INSERT INTO employees
(employee_id, employee_name, email, salary,
 hire_date, job_title, department_id, is_active)
VALUES
(101, 'Arun', 'arun@example.com', 45000, '2023-01-15', 'Developer', 1, TRUE),
(102, 'Priya', 'priya@example.com', 55000, '2022-06-10', 'HR Manager', 2, TRUE),
(103, 'Karthik', 'karthik@example.com', 65000, '2021-03-20', 'Accountant', 3, TRUE),
(104, 'Divya', 'divya@example.com', 38000, '2024-02-12', 'Marketing Executive', 4, TRUE),
(105, 'Rahul', 'rahul@example.com', 42000, '2023-08-01', 'Operations Executive', 5, TRUE),

(106, 'Ajay', 'ajay@example.com', 72000, '2020-05-18', 'Senior Developer', 1, TRUE),
(107, 'Meena', 'meena@example.com', 35000, '2024-07-22', 'HR Executive', 2, TRUE),
(108, 'Vijay', 'vijay@example.com', 58000, '2022-09-14', 'Financial Analyst', 3, TRUE),
(109, 'Sneha', 'sneha@example.com', 48000, '2023-11-05', 'Marketing Analyst', 4, TRUE),
(110, 'Surya', 'surya@example.com', 32000, '2025-01-10', 'Operations Assistant', 5, TRUE),

(111, 'Anitha', 'anitha@example.com', 60000, '2021-12-01', 'Software Engineer', 1, TRUE),
(112, 'Ravi', 'ravi@example.com', 28000, '2025-03-15', 'HR Assistant', 2, FALSE),
(113, 'Deepak', 'deepak@example.com', 75000, '2020-07-25', 'Finance Manager', 3, TRUE),
(114, 'Kavya', 'kavya@example.com', 52000, '2022-04-08', 'Marketing Manager', 4, TRUE),
(115, 'Manoj', 'manoj@example.com', 47000, '2023-05-17', 'Operations Analyst', 5, TRUE),

(116, 'Akash', 'akash@example.com', 85000, '2019-08-12', 'Tech Lead', 1, TRUE),
(117, 'Nandhini', 'nandhini@example.com', 40000, '2024-01-20', 'Recruiter', 2, TRUE),
(118, 'Suresh', 'suresh@example.com', 50000, '2023-02-11', 'Accountant', 3, FALSE),
(119, 'Pooja', 'pooja@example.com', 36000, '2025-06-19', 'Content Executive', 4, TRUE),
(120, 'Dinesh', 'dinesh@example.com', 68000, '2021-09-30', 'Operations Manager', 5, TRUE),

(121, 'Aravind', 'aravind@example.com', 90000, '2018-04-05', 'IT Manager', 1, TRUE),
(122, 'Keerthi', 'keerthi@example.com', 33000, '2025-02-14', 'HR Executive', 2, TRUE),
(123, 'Prakash', 'prakash@example.com', 62000, '2022-10-10', 'Financial Analyst', 3, TRUE),
(124, 'Swetha', 'swetha@example.com', 44000, '2024-08-21', 'Marketing Executive', 4, FALSE),
(125, 'Ganesh', 'ganesh@example.com', 39000, '2024-03-18', 'Operations Executive', 5, TRUE),

(126, 'Aishwarya', 'aishwarya@example.com', 57000, '2023-07-07', 'Software Engineer', 1, TRUE),
(127, 'Bala', 'bala@example.com', 30000, '2025-09-01', 'Trainee', NULL, TRUE),
(128, 'Harini', 'harini@example.com', 31000, '2025-10-12', 'Trainee', NULL, TRUE),
(129, 'Santhosh', 'santhosh@example.com', 46000, '2024-06-15', 'Developer', 1, FALSE),
(130, 'Yamini', 'yamini@example.com', 34000, '2025-11-20', 'Trainee', NULL, TRUE);

COMMIT;