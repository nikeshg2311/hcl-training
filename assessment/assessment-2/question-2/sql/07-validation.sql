-- Assessment 2 - Question 2
-- Final Database Validation

USE assessment2_course_enrollment_db;


-- =============================================
-- 1. VERIFY TABLE CONSTRAINTS
-- =============================================

SELECT table_name,
       constraint_name,
       constraint_type
FROM information_schema.table_constraints
WHERE table_schema = 'assessment2_course_enrollment_db'
ORDER BY table_name, constraint_type;


-- =============================================
-- 2. CONSTRAINT SUMMARY
-- =============================================

SELECT constraint_type,
       COUNT(*) AS total_constraints
FROM information_schema.table_constraints
WHERE table_schema = 'assessment2_course_enrollment_db'
GROUP BY constraint_type;


-- =============================================
-- 3. VERIFY STORAGE ENGINE
-- =============================================

SELECT table_name,
       engine
FROM information_schema.tables
WHERE table_schema = 'assessment2_course_enrollment_db'
AND table_type = 'BASE TABLE';


-- =============================================
-- 4. CHECK REFERENTIAL INTEGRITY
-- =============================================

SELECT
    (
        SELECT COUNT(*)
        FROM enrollment e
        LEFT JOIN student s
            ON e.student_id = s.student_id
        WHERE s.student_id IS NULL
    ) AS orphan_student_references,

    (
        SELECT COUNT(*)
        FROM enrollment e
        LEFT JOIN course c
            ON e.course_id = c.course_id
        WHERE c.course_id IS NULL
    ) AS orphan_course_references,

    (
        SELECT COUNT(*)
        FROM payment p
        LEFT JOIN enrollment e
            ON p.enrollment_id = e.enrollment_id
        WHERE e.enrollment_id IS NULL
    ) AS orphan_payment_references;


-- =============================================
-- 5. FINAL DATABASE VALIDATION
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

    (
        SELECT COUNT(*)
        FROM student s
        WHERE NOT EXISTS (
            SELECT 1
            FROM enrollment e
            WHERE e.student_id = s.student_id
        )
    ) AS unenrolled_students,

    (
        SELECT COUNT(*)
        FROM payment
        WHERE payment_status = 'SUCCESS'
    ) AS successful_payments,

    (
        SELECT SUM(amount)
        FROM payment
        WHERE payment_status = 'SUCCESS'
    ) AS total_revenue,

    CASE
        WHEN (SELECT COUNT(*) FROM student) = 10
         AND (SELECT COUNT(*) FROM course) = 5
         AND (SELECT COUNT(*) FROM enrollment) = 15
         AND (SELECT COUNT(*) FROM payment) = 15
        THEN 'PASS'
        ELSE 'FAIL'
    END AS record_count_validation;