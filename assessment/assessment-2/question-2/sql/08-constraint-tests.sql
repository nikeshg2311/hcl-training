-- Assessment 2 - Question 2
-- Negative Constraint Testing

USE assessment2_course_enrollment_db;


-- =============================================
-- TEST 1: UNIQUE CONSTRAINT
-- Attempt to assign an existing email
-- Expected Error: 1062
-- =============================================

START TRANSACTION;

UPDATE student
SET email = (
    SELECT existing_email
    FROM (
        SELECT email AS existing_email
        FROM student
        WHERE student_id = 101
    ) AS existing_student
)
WHERE student_id = 102;

ROLLBACK;


-- =============================================
-- TEST 2: FOREIGN KEY CONSTRAINT
-- Attempt to enroll a nonexistent student
-- Expected Error: 1452
-- =============================================

START TRANSACTION;

INSERT INTO enrollment
(enrollment_id, student_id, course_id,
 enrollment_date, status)
VALUES
(9991, 99999, 201, '2026-12-06', 'ACTIVE');

ROLLBACK;


-- =============================================
-- TEST 3: CHECK CONSTRAINT
-- Attempt to insert a negative course fee
-- Expected Error: 3819
-- =============================================

START TRANSACTION;

UPDATE course
SET course_fee = -5000.00
WHERE course_id = 201;

ROLLBACK;


-- =============================================
-- FINAL VALIDATION AFTER NEGATIVE TESTS
-- =============================================

SELECT
    (SELECT COUNT(*) FROM student)
        AS total_students,

    (SELECT COUNT(*) FROM course)
        AS total_courses,

    (SELECT COUNT(*) FROM enrollment)
        AS total_enrollments,

    (SELECT COUNT(*) FROM payment)
        AS total_payments,

    (SELECT COUNT(*) FROM course
     WHERE course_fee < 0)
        AS invalid_course_fees,

    (SELECT COUNT(*) FROM enrollment
     WHERE enrollment_id = 9991)
        AS invalid_enrollments,

    (SELECT COUNT(*) - COUNT(DISTINCT email)
     FROM student)
        AS duplicate_emails,

    (SELECT SUM(amount) FROM payment
     WHERE payment_status = 'SUCCESS')
        AS total_revenue;