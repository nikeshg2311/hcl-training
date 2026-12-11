
-- Assignment 5 - SQL and Database
-- Final Database Validation

USE assignment5_course_db;


-- ==========================================
-- 1. Verify table constraints
-- ==========================================

SELECT table_name,
       constraint_name,
       constraint_type
FROM information_schema.table_constraints
WHERE table_schema = 'assignment5_course_db'
ORDER BY table_name, constraint_type;


-- ==========================================
-- 2. Constraint summary
-- ==========================================

SELECT constraint_type,
       COUNT(*) AS total_constraints
FROM information_schema.table_constraints
WHERE table_schema = 'assignment5_course_db'
GROUP BY constraint_type;


-- ==========================================
-- 3. Verify storage engines
-- ==========================================

SELECT table_name, engine
FROM information_schema.tables
WHERE table_schema = 'assignment5_course_db'
  AND table_type = 'BASE TABLE';


-- ==========================================
-- 4. Verify referential integrity
-- ==========================================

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
    ) AS orphan_course_references;


-- ==========================================
-- 5. Verify data quality
-- ==========================================

SELECT
    (
        SELECT COUNT(*) - COUNT(DISTINCT email)
        FROM student
    ) AS duplicate_emails,

    (
        SELECT COUNT(*)
        FROM enrollment
        WHERE marks < 0 OR marks > 100
    ) AS invalid_marks,

    (
        SELECT COUNT(*)
        FROM course
        WHERE course_fee < 0
    ) AS invalid_course_fees,

    (
        SELECT COUNT(*)
        FROM (
            SELECT student_id, course_id
            FROM enrollment
            GROUP BY student_id, course_id
            HAVING COUNT(*) > 1
        ) AS duplicates
    ) AS duplicate_enrollments;


-- ==========================================
-- 6. Final record count validation
-- ==========================================

SELECT
    (SELECT COUNT(*) FROM student)
        AS total_students,

    (SELECT COUNT(*) FROM course)
        AS total_courses,

    (SELECT COUNT(*) FROM enrollment)
        AS total_enrollments,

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
        SELECT marks
        FROM enrollment
        WHERE enrollment_id = 1001
    ) AS restored_marks,

    CASE
        WHEN (SELECT COUNT(*) FROM student) = 10
         AND (SELECT COUNT(*) FROM course) = 5
         AND (SELECT COUNT(*) FROM enrollment) = 15
         AND (SELECT marks FROM enrollment
              WHERE enrollment_id = 1001) = 85
        THEN 'PASS'
        ELSE 'FAIL'
    END AS final_validation;
