-- Assessment 2 - Question 2
-- Sample data insertion

USE assessment2_course_enrollment_db;

START TRANSACTION;

-- =============================================
-- 1. INSERT 10 STUDENT RECORDS
-- =============================================

INSERT INTO student
(student_id, student_name, department, email, admission_date)
VALUES
(101, 'Arun', 'IT', 'arun@example.com', '2023-08-01'),
(102, 'Priya', 'CSE', 'priya@example.com', '2023-08-01'),
(103, 'Kumar', 'ECE', 'kumar@example.com', '2024-08-01'),
(104, 'Divya', 'IT', 'divya@example.com', '2023-08-01'),
(105, 'Ajay', 'MECH', 'ajay@example.com', '2024-08-01'),
(106, 'Kavya', 'CSE', 'kavya@example.com', '2023-08-01'),
(107, 'Rahul', 'ECE', 'rahul@example.com', '2024-08-01'),
(108, 'Sneha', 'IT', 'sneha@example.com', '2023-08-01'),
(109, 'Manoj', 'MECH', 'manoj@example.com', '2024-08-01'),
(110, 'Anitha', 'CSE', 'anitha@example.com', '2023-08-01');


-- =============================================
-- 2. INSERT 5 COURSE RECORDS
-- =============================================

INSERT INTO course
(course_id, course_name, category, course_fee)
VALUES
(201, 'Java Full Stack', 'Programming', 15000.00),
(202, 'SQL and Database Management', 'Database', 8000.00),
(203, 'Python Programming', 'Programming', 5000.00),
(204, 'Artificial Intelligence', 'AI and ML', 25000.00),
(205, 'Web Development', 'Web Technology', 20000.00);


-- =============================================
-- 3. INSERT 15 ENROLLMENT RECORDS
-- =============================================

INSERT INTO enrollment
(enrollment_id, student_id, course_id, enrollment_date, status)
VALUES
(1001, 101, 201, '2026-12-01', 'ACTIVE'),
(1002, 101, 202, '2026-12-01', 'ACTIVE'),
(1003, 102, 201, '2026-12-01', 'ACTIVE'),
(1004, 102, 204, '2026-12-02', 'ACTIVE'),
(1005, 103, 202, '2026-12-02', 'ACTIVE'),
(1006, 104, 201, '2026-12-02', 'ACTIVE'),
(1007, 104, 203, '2026-12-03', 'COMPLETED'),
(1008, 105, 203, '2026-12-03', 'ACTIVE'),
(1009, 106, 201, '2026-12-03', 'ACTIVE'),
(1010, 106, 202, '2026-12-04', 'ACTIVE'),
(1011, 106, 205, '2026-12-04', 'ACTIVE'),
(1012, 107, 202, '2026-12-04', 'ACTIVE'),
(1013, 108, 201, '2026-12-05', 'ACTIVE'),
(1014, 108, 204, '2026-12-05', 'ACTIVE'),
(1015, 108, 205, '2026-12-05', 'ACTIVE');


-- =============================================
-- 4. INSERT 15 PAYMENT RECORDS
-- =============================================

INSERT INTO payment
(payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES
(5001, 1001, 15000.00, '2026-12-01', 'SUCCESS'),
(5002, 1002, 8000.00, '2026-12-01', 'SUCCESS'),
(5003, 1003, 15000.00, '2026-12-01', 'SUCCESS'),
(5004, 1004, 25000.00, '2026-12-02', 'PENDING'),
(5005, 1005, 8000.00, '2026-12-02', 'SUCCESS'),
(5006, 1006, 15000.00, '2026-12-02', 'SUCCESS'),
(5007, 1007, 5000.00, '2026-12-03', 'SUCCESS'),
(5008, 1008, 5000.00, '2026-12-03', 'FAILED'),
(5009, 1009, 15000.00, '2026-12-03', 'SUCCESS'),
(5010, 1010, 8000.00, '2026-12-04', 'PENDING'),
(5011, 1011, 20000.00, '2026-12-04', 'SUCCESS'),
(5012, 1012, 8000.00, '2026-12-04', 'SUCCESS'),
(5013, 1013, 15000.00, '2026-12-05', 'SUCCESS'),
(5014, 1014, 25000.00, '2026-12-05', 'FAILED'),
(5015, 1015, 20000.00, '2026-12-05', 'SUCCESS');

COMMIT;


-- =============================================
-- 5. VERIFY RECORD COUNTS
-- =============================================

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

SELECT 'Payment', COUNT(*)
FROM payment

UNION ALL

SELECT 'TOTAL',
       (SELECT COUNT(*) FROM student) +
       (SELECT COUNT(*) FROM course) +
       (SELECT COUNT(*) FROM enrollment) +
       (SELECT COUNT(*) FROM payment);