
-- Assignment 5 - SQL and Database
-- Transaction Management

USE assignment5_course_db;


-- ==========================================
-- SECTION 1: Verify initial data
-- ==========================================

SELECT enrollment_id,
       student_id,
       course_id,
       marks
FROM enrollment
WHERE enrollment_id = 1001;

SELECT table_name, engine
FROM information_schema.tables
WHERE table_schema = 'assignment5_course_db'
  AND table_name = 'enrollment';


-- ==========================================
-- SECTION 2: Successful transaction - COMMIT
-- ==========================================

START TRANSACTION;

UPDATE enrollment
SET marks = 95
WHERE enrollment_id = 1001;

COMMIT;

SELECT enrollment_id,
       marks,
       95 AS expected_marks,
       CASE
           WHEN marks = 95 THEN 'PASS'
           ELSE 'FAIL'
       END AS commit_validation
FROM enrollment
WHERE enrollment_id = 1001;


-- ==========================================
-- SECTION 3: Transaction - ROLLBACK
-- ==========================================

START TRANSACTION;

UPDATE enrollment
SET marks = 40
WHERE enrollment_id = 1001;

-- Verify temporary change

SELECT enrollment_id,
       marks AS temporary_marks
FROM enrollment
WHERE enrollment_id = 1001;

ROLLBACK;

-- Verify restoration of committed value

SELECT enrollment_id,
       marks,
       95 AS expected_marks,
       CASE
           WHEN marks = 95 THEN 'PASS'
           ELSE 'FAIL'
       END AS rollback_validation
FROM enrollment
WHERE enrollment_id = 1001;


-- ==========================================
-- SECTION 4: Restore original sample data
-- ==========================================

START TRANSACTION;

UPDATE enrollment
SET marks = 85
WHERE enrollment_id = 1001;

COMMIT;


-- ==========================================
-- SECTION 5: Final validation
-- ==========================================

SELECT
    (SELECT COUNT(*) FROM student)
        AS total_students,

    (SELECT COUNT(*) FROM course)
        AS total_courses,

    (SELECT COUNT(*) FROM enrollment)
        AS total_enrollments,

    (SELECT marks FROM enrollment
     WHERE enrollment_id = 1001)
        AS restored_marks,

    CASE
        WHEN (SELECT COUNT(*) FROM student) = 10
         AND (SELECT COUNT(*) FROM course) = 5
         AND (SELECT COUNT(*) FROM enrollment) = 15
         AND (SELECT marks FROM enrollment
              WHERE enrollment_id = 1001) = 85
        THEN 'PASS'
        ELSE 'FAIL'
    END AS final_validation;
