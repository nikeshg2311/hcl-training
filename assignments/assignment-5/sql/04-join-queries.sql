
-- Assignment 5 - SQL and Database
-- INNER JOIN and LEFT JOIN

USE assignment5_course_db;


-- ==========================================
-- QUERY 1: INNER JOIN
-- Display enrolled students and their courses
-- ==========================================

SELECT s.student_id,
       s.student_name,
       s.department,
       c.course_name,
       e.enrollment_date,
       e.marks
FROM student s
INNER JOIN enrollment e
    ON s.student_id = e.student_id
INNER JOIN course c
    ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_id;


-- ==========================================
-- QUERY 2: LEFT JOIN
-- Display all students and their courses
-- Including students without enrollments
-- ==========================================

SELECT s.student_id,
       s.student_name,
       s.department,
       c.course_name,
       e.marks
FROM student s
LEFT JOIN enrollment e
    ON s.student_id = e.student_id
LEFT JOIN course c
    ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_id;


-- ==========================================
-- QUERY 3: Students without enrollments
-- ==========================================

SELECT s.student_id,
       s.student_name,
       s.department
FROM student s
LEFT JOIN enrollment e
    ON s.student_id = e.student_id
WHERE e.enrollment_id IS NULL
ORDER BY s.student_id;


-- ==========================================
-- QUERY 4: CONSOLIDATED VALIDATION
-- ==========================================

SELECT 'INNER JOIN' AS query_name,
       (SELECT COUNT(*) FROM enrollment)
           AS expected_count,
       COUNT(*) AS actual_count,
       CASE
           WHEN COUNT(*) =
               (SELECT COUNT(*) FROM enrollment)
           THEN 'PASS'
           ELSE 'FAIL'
       END AS validation
FROM student s
INNER JOIN enrollment e
    ON s.student_id = e.student_id
INNER JOIN course c
    ON e.course_id = c.course_id

UNION ALL

SELECT 'LEFT JOIN',
       (SELECT COUNT(*) FROM enrollment)
       +
       (SELECT COUNT(*) FROM student s2
        WHERE NOT EXISTS (
            SELECT 1 FROM enrollment e2
            WHERE e2.student_id = s2.student_id
        )),
       COUNT(*),
       CASE
           WHEN COUNT(*) =
               (SELECT COUNT(*) FROM enrollment)
               +
               (SELECT COUNT(*) FROM student s2
                WHERE NOT EXISTS (
                    SELECT 1 FROM enrollment e2
                    WHERE e2.student_id = s2.student_id
                ))
           THEN 'PASS'
           ELSE 'FAIL'
       END
FROM student s
LEFT JOIN enrollment e
    ON s.student_id = e.student_id
LEFT JOIN course c
    ON e.course_id = c.course_id

UNION ALL

SELECT 'Students without enrollments',
       (SELECT COUNT(*) FROM student s2
        WHERE NOT EXISTS (
            SELECT 1 FROM enrollment e2
            WHERE e2.student_id = s2.student_id
        )),
       COUNT(*),
       CASE
           WHEN COUNT(*) =
               (SELECT COUNT(*) FROM student s2
                WHERE NOT EXISTS (
                    SELECT 1 FROM enrollment e2
                    WHERE e2.student_id = s2.student_id
                ))
           THEN 'PASS'
           ELSE 'FAIL'
       END
FROM student s
LEFT JOIN enrollment e
    ON s.student_id = e.student_id
WHERE e.enrollment_id IS NULL;
