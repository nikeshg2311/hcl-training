
-- Assignment 5 - SQL and Database
-- SELECT Queries and Filtering Operations

USE assignment5_course_db;


-- ==========================================
-- QUERY 1: WHERE
-- Retrieve students from the IT department
-- ==========================================

SELECT student_id,
       student_name,
       department,
       email
FROM student
WHERE department = 'IT'
ORDER BY student_id;


-- ==========================================
-- QUERY 2: IN
-- Retrieve students from IT and CSE
-- ==========================================

SELECT student_id,
       student_name,
       department
FROM student
WHERE department IN ('IT', 'CSE')
ORDER BY student_id;


-- ==========================================
-- QUERY 3: BETWEEN
-- Retrieve courses with fees between
-- 8000 and 15000
-- ==========================================

SELECT course_id,
       course_name,
       course_fee
FROM course
WHERE course_fee BETWEEN 8000 AND 15000
ORDER BY course_fee;


-- ==========================================
-- QUERY 4: LIKE
-- Retrieve students whose names start with A
-- ==========================================

SELECT student_id,
       student_name,
       department
FROM student
WHERE student_name LIKE 'A%'
ORDER BY student_id;


-- ==========================================
-- QUERY 5: LIKE
-- Retrieve courses containing Programming
-- ==========================================

SELECT course_id,
       course_name,
       category
FROM course
WHERE course_name LIKE '%Programming%'
ORDER BY course_id;


-- ==========================================
-- QUERY 6: BETWEEN
-- Retrieve enrollments with marks from 80 to 90
-- ==========================================

SELECT enrollment_id,
       student_id,
       course_id,
       marks
FROM enrollment
WHERE marks BETWEEN 80 AND 90
ORDER BY marks DESC, enrollment_id;


-- ==========================================
-- QUERY 7: CONSOLIDATED VALIDATION
-- ==========================================

SELECT 'WHERE - IT students' AS query_name,
       4 AS expected_count,
       COUNT(*) AS actual_count,
       CASE WHEN COUNT(*) = 4
            THEN 'PASS' ELSE 'FAIL'
       END AS validation
FROM student
WHERE department = 'IT'

UNION ALL

SELECT 'IN - IT and CSE students',
       7,
       COUNT(*),
       CASE WHEN COUNT(*) = 7
            THEN 'PASS' ELSE 'FAIL'
       END
FROM student
WHERE department IN ('IT', 'CSE')

UNION ALL

SELECT 'BETWEEN - Course fees',
       4,
       COUNT(*),
       CASE WHEN COUNT(*) = 4
            THEN 'PASS' ELSE 'FAIL'
       END
FROM course
WHERE course_fee BETWEEN 8000 AND 15000

UNION ALL

SELECT 'LIKE - Names starting with A',
       3,
       COUNT(*),
       CASE WHEN COUNT(*) = 3
            THEN 'PASS' ELSE 'FAIL'
       END
FROM student
WHERE student_name LIKE 'A%'

UNION ALL

SELECT 'LIKE - Programming courses',
       2,
       COUNT(*),
       CASE WHEN COUNT(*) = 2
            THEN 'PASS' ELSE 'FAIL'
       END
FROM course
WHERE course_name LIKE '%Programming%'

UNION ALL

SELECT 'BETWEEN - Marks 80 to 90',
       7,
       COUNT(*),
       CASE WHEN COUNT(*) = 7
            THEN 'PASS' ELSE 'FAIL'
       END
FROM enrollment
WHERE marks BETWEEN 80 AND 90;
