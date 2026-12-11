
-- Assignment 5 - SQL and Database
-- Course-wise Aggregate Reports

USE assignment5_course_db;


-- ==========================================
-- QUERY 1: Course-wise enrollment report
-- GROUP BY, COUNT and AVG
-- ==========================================

SELECT c.course_id,
       c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments,
       ROUND(AVG(e.marks), 2) AS average_marks
FROM course c
LEFT JOIN enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_id;


-- ==========================================
-- QUERY 2: Courses with at least 3 enrollments
-- GROUP BY, COUNT and HAVING
-- ==========================================

SELECT c.course_id,
       c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments,
       ROUND(AVG(e.marks), 2) AS average_marks
FROM course c
INNER JOIN enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) >= 3
ORDER BY total_enrollments DESC, c.course_id;


-- ==========================================
-- QUERY 3: Courses with average marks >= 80
-- GROUP BY, AVG and HAVING
-- ==========================================

SELECT c.course_id,
       c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments,
       ROUND(AVG(e.marks), 2) AS average_marks
FROM course c
INNER JOIN enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING AVG(e.marks) >= 80
ORDER BY AVG(e.marks) DESC, c.course_id;


-- ==========================================
-- QUERY 4: Detailed course performance report
-- ==========================================

SELECT c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments,
       ROUND(AVG(e.marks), 2) AS average_marks,
       MAX(e.marks) AS highest_marks,
       MIN(e.marks) AS lowest_marks
FROM course c
LEFT JOIN enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY AVG(e.marks) DESC, c.course_id;


-- ==========================================
-- QUERY 5: Consolidated validation
-- ==========================================

WITH course_report AS (
    SELECT c.course_id,
           COUNT(e.enrollment_id) AS total_enrollments,
           AVG(e.marks) AS average_marks
    FROM course c
    LEFT JOIN enrollment e
        ON c.course_id = e.course_id
    GROUP BY c.course_id
)

SELECT COUNT(*) AS total_courses,
       SUM(total_enrollments) AS total_enrollments,

       CASE
           WHEN COUNT(*) = 5
           THEN 'PASS'
           ELSE 'FAIL'
       END AS course_count_validation,

       CASE
           WHEN SUM(total_enrollments) = 15
           THEN 'PASS'
           ELSE 'FAIL'
       END AS enrollment_count_validation,

       CASE
           WHEN SUM(
               CASE
                   WHEN average_marks < 0
                        OR average_marks > 100
                   THEN 1
                   ELSE 0
               END
           ) = 0
           THEN 'PASS'
           ELSE 'FAIL'
       END AS marks_range_validation

FROM course_report;
