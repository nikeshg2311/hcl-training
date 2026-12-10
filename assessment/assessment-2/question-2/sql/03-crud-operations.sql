-- Assessment 2 - Question 2
-- CRUD Operations

USE assessment2_course_enrollment_db;


-- =============================================
-- 1. CREATE - Insert a new student
-- =============================================

INSERT INTO student
(student_id, student_name, department, email, admission_date)
VALUES
(111, 'Karthik', 'IT', 'karthik@example.com', '2024-08-01');


-- =============================================
-- 2. READ - Retrieve the inserted student
-- =============================================

SELECT *
FROM student
WHERE student_id = 111;


-- =============================================
-- 3. UPDATE - Modify student details
-- =============================================

UPDATE student
SET department = 'CSE',
    email = 'karthik.cse@example.com'
WHERE student_id = 111;


-- Verify updated details

SELECT *
FROM student
WHERE student_id = 111;


-- =============================================
-- 4. DELETE - Remove temporary student
-- =============================================

DELETE FROM student
WHERE student_id = 111;


-- =============================================
-- 5. VALIDATE CRUD OPERATIONS
-- =============================================

SELECT
    COUNT(*) AS total_students,

    COUNT(CASE
        WHEN student_id = 111 THEN 1
    END) AS temporary_student_count,

    CASE
        WHEN COUNT(*) = 10
        AND COUNT(CASE
            WHEN student_id = 111 THEN 1
        END) = 0
        THEN 'PASS'
        ELSE 'FAIL'
    END AS validation_result

FROM student;