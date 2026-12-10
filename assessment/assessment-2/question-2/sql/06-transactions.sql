-- Assessment 2 - Question 2
-- Transaction Management and ACID Properties

USE assessment2_course_enrollment_db;


-- =============================================
-- SCENARIO 1: SUCCESSFUL TRANSACTION
-- COMMIT
-- =============================================

START TRANSACTION;

-- Enroll Manoj in Java Full Stack

INSERT INTO enrollment
(enrollment_id, student_id, course_id,
 enrollment_date, status)
VALUES
(1016, 109, 201, '2026-12-06', 'ACTIVE');


-- Record successful course payment

INSERT INTO payment
(payment_id, enrollment_id, amount,
 payment_date, payment_status)
VALUES
(5016, 1016, 15000.00, '2026-12-06', 'SUCCESS');


-- Permanently save both operations

COMMIT;


-- Verify committed transaction

SELECT e.enrollment_id,
       s.student_name,
       c.course_name,
       e.status AS enrollment_status,
       p.amount,
       p.payment_status
FROM enrollment e
INNER JOIN student s
    ON e.student_id = s.student_id
INNER JOIN course c
    ON e.course_id = c.course_id
INNER JOIN payment p
    ON e.enrollment_id = p.enrollment_id
WHERE e.enrollment_id = 1016;


-- =============================================
-- SCENARIO 2: CANCELLED TRANSACTION
-- ROLLBACK
-- =============================================

START TRANSACTION;


-- Temporarily enroll Anitha in Python Programming

INSERT INTO enrollment
(enrollment_id, student_id, course_id,
 enrollment_date, status)
VALUES
(1017, 110, 203, '2026-12-06', 'ACTIVE');


-- Temporarily record payment

INSERT INTO payment
(payment_id, enrollment_id, amount,
 payment_date, payment_status)
VALUES
(5017, 1017, 5000.00, '2026-12-06', 'PENDING');


-- Verify records before rollback

SELECT
    (SELECT COUNT(*)
     FROM enrollment
     WHERE enrollment_id = 1017)
        AS temporary_enrollment,

    (SELECT COUNT(*)
     FROM payment
     WHERE payment_id = 5017)
        AS temporary_payment;


-- Simulate cancellation before confirmation

ROLLBACK;


-- Verify that both operations were reversed

SELECT
    (SELECT COUNT(*)
     FROM enrollment
     WHERE enrollment_id = 1017)
        AS rolled_back_enrollment,

    (SELECT COUNT(*)
     FROM payment
     WHERE payment_id = 5017)
        AS rolled_back_payment,

    CASE
        WHEN NOT EXISTS (
            SELECT 1 FROM enrollment
            WHERE enrollment_id = 1017
        )
        AND NOT EXISTS (
            SELECT 1 FROM payment
            WHERE payment_id = 5017
        )
        THEN 'PASS'
        ELSE 'FAIL'
    END AS rollback_validation;


-- =============================================
-- SCENARIO 3: CLEANUP DEMONSTRATION RECORDS
-- =============================================

START TRANSACTION;

-- Delete child record first

DELETE FROM payment
WHERE payment_id = 5016;

-- Delete parent record

DELETE FROM enrollment
WHERE enrollment_id = 1016;

COMMIT;


-- =============================================
-- FINAL TRANSACTION VALIDATION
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

    CASE
        WHEN (SELECT COUNT(*) FROM student) = 10
         AND (SELECT COUNT(*) FROM course) = 5
         AND (SELECT COUNT(*) FROM enrollment) = 15
         AND (SELECT COUNT(*) FROM payment) = 15
         AND NOT EXISTS (
             SELECT 1 FROM enrollment
             WHERE enrollment_id IN (1016, 1017)
         )
         AND NOT EXISTS (
             SELECT 1 FROM payment
             WHERE payment_id IN (5016, 5017)
         )
        THEN 'PASS'
        ELSE 'FAIL'
    END AS final_validation;