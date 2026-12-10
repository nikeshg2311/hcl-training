-- Assessment 2 - Question 2
-- Views and Indexes

USE assessment2_course_enrollment_db;


-- =============================================
-- TASK 10: CREATE VIEW
-- Student enrollment and payment details
-- =============================================

CREATE OR REPLACE VIEW vw_student_enrollment_payment AS

SELECT s.student_name,
       c.course_name,
       e.enrollment_date,
       COALESCE(p.payment_status, 'NOT PAID')
           AS payment_status

FROM student s

INNER JOIN enrollment e
    ON s.student_id = e.student_id

INNER JOIN course c
    ON e.course_id = c.course_id

LEFT JOIN payment p
    ON e.enrollment_id = p.enrollment_id;


-- Retrieve records using the view

SELECT *
FROM vw_student_enrollment_payment
ORDER BY student_name, course_name;


-- =============================================
-- TASK 11: CREATE INDEX
-- Student enrollment search optimization
-- =============================================

-- Check existing indexes

SHOW INDEX FROM enrollment;


-- Execution plan before creating index

EXPLAIN
SELECT enrollment_id,
       student_id,
       course_id,
       enrollment_date,
       status
FROM enrollment
WHERE student_id = 106
  AND status = 'ACTIVE'
ORDER BY enrollment_date;


-- Create composite index

CREATE INDEX idx_enrollment_student_status_date
ON enrollment (
    student_id,
    status,
    enrollment_date
);


-- Execution plan after creating index

EXPLAIN
SELECT enrollment_id,
       student_id,
       course_id,
       enrollment_date,
       status
FROM enrollment
WHERE student_id = 106
  AND status = 'ACTIVE'
ORDER BY enrollment_date;


-- Verify index creation

SHOW INDEX FROM enrollment
WHERE Key_name = 'idx_enrollment_student_status_date';


-- Retrieve student enrollment details

SELECT enrollment_id,
       student_id,
       course_id,
       enrollment_date,
       status
FROM enrollment
WHERE student_id = 106
  AND status = 'ACTIVE'
ORDER BY enrollment_date;