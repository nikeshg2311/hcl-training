
-- Assignment 5 - SQL and Database
-- Sample Data Insertion

USE assignment5_course_db;

START TRANSACTION;

-- ==========================================
-- 1. INSERT 10 STUDENT RECORDS
-- ==========================================

INSERT INTO student
(student_id, student_name, department, email, admission_date)
VALUES
(101, 'Arun', 'IT', 'arun@example.com', '2026-06-01'),
(102, 'Priya', 'CSE', 'priya@example.com', '2026-06-02'),
(103, 'Kumar', 'ECE', 'kumar@example.com', '2026-06-03'),
(104, 'Divya', 'IT', 'divya@example.com', '2026-06-04'),
(105, 'Ajay', 'MECH', 'ajay@example.com', '2026-06-05'),
(106, 'Kavya', 'CSE', 'kavya@example.com', '2026-06-06'),
(107, 'Rahul', 'ECE', 'rahul@example.com', '2026-06-07'),
(108, 'Sneha', 'IT', 'sneha@example.com', '2026-06-08'),
(109, 'Manoj', 'CSE', 'manoj@example.com', '2026-06-09'),
(110, 'Anitha', 'IT', 'anitha@example.com', '2026-06-10');


-- ==========================================
-- 2. INSERT 5 COURSE RECORDS
-- ==========================================

INSERT INTO course
(course_id, course_name, category, course_fee, duration_months)
VALUES
(201, 'Java Programming', 'Programming', 12000.00, 3),
(202, 'SQL and Database', 'Database', 8000.00, 2),
(203, 'Python Programming', 'Programming', 10000.00, 3),
(204, 'Web Development', 'Web Technology', 15000.00, 4),
(205, 'Machine Learning', 'AI and ML', 20000.00, 6);


-- ==========================================
-- 3. INSERT 15 ENROLLMENT RECORDS
-- ==========================================

INSERT INTO enrollment
(enrollment_id, student_id, course_id, enrollment_date, marks)
VALUES
(1001, 101, 201, '2026-07-01', 85.00),
(1002, 101, 202, '2026-07-01', 90.00),
(1003, 102, 201, '2026-07-02', 92.00),
(1004, 102, 205, '2026-07-02', 88.00),
(1005, 103, 202, '2026-07-03', 75.00),
(1006, 104, 201, '2026-07-03', 78.00),
(1007, 104, 203, '2026-07-04', 82.00),
(1008, 105, 203, '2026-07-04', 65.00),
(1009, 106, 201, '2026-07-05', 95.00),
(1010, 106, 202, '2026-07-05', 89.00),
(1011, 106, 204, '2026-07-06', 91.00),
(1012, 107, 204, '2026-07-06', 72.00),
(1013, 108, 201, '2026-07-07', 88.00),
(1014, 108, 205, '2026-07-07', NULL),
(1015, 108, 202, '2026-07-08', 84.00);


-- Save all inserted records

COMMIT;


-- ==========================================
-- 4. VERIFY INSERTED RECORDS
-- ==========================================

SELECT 'Student' AS table_name,
       COUNT(*) AS total_records
FROM student

UNION ALL

SELECT 'Course', COUNT(*)
FROM course

UNION ALL

SELECT 'Enrollment', COUNT(*)
FROM enrollment

UNION ALL

SELECT 'TOTAL',
       (SELECT COUNT(*) FROM student) +
       (SELECT COUNT(*) FROM course) +
       (SELECT COUNT(*) FROM enrollment);
