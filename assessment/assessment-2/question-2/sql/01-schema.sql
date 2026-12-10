-- Assessment 2 - Question 2
-- Online Course Enrollment and Analytics Management System

-- Create database
CREATE DATABASE IF NOT EXISTS assessment2_course_enrollment_db;

USE assessment2_course_enrollment_db;


-- =============================================
-- 1. STUDENT TABLE
-- =============================================

CREATE TABLE student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE NOT NULL,

    CONSTRAINT chk_student_id
        CHECK (student_id > 0),

    CONSTRAINT chk_student_name
        CHECK (TRIM(student_name) <> ''),

    CONSTRAINT chk_department
        CHECK (TRIM(department) <> ''),

    CONSTRAINT chk_student_email
        CHECK (email LIKE '%_@_%._%')
) ENGINE = InnoDB;


-- =============================================
-- 2. COURSE TABLE
-- =============================================

CREATE TABLE course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10,2) NOT NULL,

    CONSTRAINT chk_course_id
        CHECK (course_id > 0),

    CONSTRAINT chk_course_name
        CHECK (TRIM(course_name) <> ''),

    CONSTRAINT chk_course_category
        CHECK (TRIM(category) <> ''),

    CONSTRAINT chk_course_fee
        CHECK (course_fee >= 0)
) ENGINE = InnoDB;


-- =============================================
-- 3. ENROLLMENT TABLE
-- =============================================

CREATE TABLE enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id)
        REFERENCES student(student_id),

    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id)
        REFERENCES course(course_id),

    CONSTRAINT uq_student_course
        UNIQUE (student_id, course_id),

    CONSTRAINT chk_enrollment_id
        CHECK (enrollment_id > 0),

    CONSTRAINT chk_enrollment_status
        CHECK (status IN (
            'ACTIVE', 'COMPLETED', 'CANCELLED'
        ))
) ENGINE = InnoDB;


-- =============================================
-- 4. PAYMENT TABLE
-- =============================================

CREATE TABLE payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    CONSTRAINT fk_payment_enrollment
        FOREIGN KEY (enrollment_id)
        REFERENCES enrollment(enrollment_id),

    CONSTRAINT chk_payment_id
        CHECK (payment_id > 0),

    CONSTRAINT chk_payment_amount
        CHECK (amount > 0),

    CONSTRAINT chk_payment_status
        CHECK (payment_status IN (
            'SUCCESS', 'PENDING', 'FAILED'
        ))
) ENGINE = InnoDB;


-- =============================================
-- VERIFY TABLE CREATION
-- =============================================

SHOW TABLES;