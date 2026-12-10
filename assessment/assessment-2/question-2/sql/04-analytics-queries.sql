-- Assessment 2 - Question 2
-- SQL Analytics Queries

USE assessment2_course_enrollment_db;


-- =============================================
-- TASK 3: Retrieve IT department students
-- WHERE
-- =============================================

SELECT student_id,
       student_name,
       department,
       email
FROM student
WHERE department = 'IT'
ORDER BY student_id;


-- =============================================
-- TASK 4: Courses with fees between 5000 and 20000
-- BETWEEN
-- =============================================

SELECT course_id,
       course_name,
       category,
       course_fee
FROM course
WHERE course_fee BETWEEN 5000 AND 20000
ORDER BY course_fee;


-- =============================================
-- TASK 5: Students enrolled in multiple courses
-- INNER JOIN, GROUP BY, HAVING
-- =============================================

SELECT s.student_id,
       s.student_name,
       s.department,
       COUNT(DISTINCT e.course_id) AS total_courses
FROM student s
INNER JOIN enrollment e
    ON s.student_id = e.student_id
GROUP BY s.student_id,
         s.student_name,
         s.department
HAVING COUNT(DISTINCT e.course_id) > 1
ORDER BY total_courses DESC, s.student_id;


-- =============================================
-- TASK 6: Display all students including
-- students without enrollments
-- LEFT JOIN
-- =============================================

SELECT s.student_id,
       s.student_name,
       s.department,
       c.course_name,
       e.enrollment_date,
       COALESCE(e.status, 'NOT ENROLLED') AS status
FROM student s
LEFT JOIN enrollment e
    ON s.student_id = e.student_id
LEFT JOIN course c
    ON e.course_id = c.course_id
ORDER BY s.student_id, e.enrollment_id;


-- =============================================
-- TASK 7: Course-wise enrollment report
-- GROUP BY and COUNT
-- =============================================

SELECT c.course_id,
       c.course_name,
       c.category,
       COUNT(e.enrollment_id) AS total_enrollments
FROM course c
LEFT JOIN enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id,
         c.course_name,
         c.category
ORDER BY total_enrollments DESC, c.course_id;


-- =============================================
-- TASK 8: Courses having more than 3 enrollments
-- HAVING
-- =============================================

SELECT c.course_id,
       c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments
FROM course c
INNER JOIN enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3
ORDER BY total_enrollments DESC, c.course_id;


-- =============================================
-- TASK 9: Total successful payment revenue
-- SUM
-- =============================================

SELECT COUNT(*) AS successful_payments,
       COALESCE(SUM(amount), 0) AS total_revenue
FROM payment
WHERE payment_status = 'SUCCESS';


-- =============================================
-- TASK 13: Students with incomplete payments
-- JOIN and correlated subquery
-- =============================================

SELECT s.student_id,
       s.student_name,
       e.enrollment_id,
       c.course_name,
       c.course_fee,

       COALESCE((
           SELECT SUM(p.amount)
           FROM payment p
           WHERE p.enrollment_id = e.enrollment_id
             AND p.payment_status = 'SUCCESS'
       ), 0) AS amount_paid,

       c.course_fee - COALESCE((
           SELECT SUM(p.amount)
           FROM payment p
           WHERE p.enrollment_id = e.enrollment_id
             AND p.payment_status = 'SUCCESS'
       ), 0) AS outstanding_amount

FROM student s
INNER JOIN enrollment e
    ON s.student_id = e.student_id
INNER JOIN course c
    ON e.course_id = c.course_id

WHERE e.status <> 'CANCELLED'
  AND c.course_fee > COALESCE((
      SELECT SUM(p.amount)
      FROM payment p
      WHERE p.enrollment_id = e.enrollment_id
        AND p.payment_status = 'SUCCESS'
  ), 0)

ORDER BY s.student_id, e.enrollment_id;