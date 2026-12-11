
-- Assignment 5 - SQL and Database
-- Database Schema Creation

CREATE DATABASE IF NOT EXISTS assignment5_course_db;

USE assignment5_course_db;


-- ==========================================
-- 1. STUDENT TABLE
-- ==========================================

CREATE TABLE student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE NOT NULL
) ENGINE = InnoDB;


-- ==========================================
-- 2. COURSE TABLE
-- ==========================================

CREATE TABLE course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10, 2) NOT NULL,
    duration_months INT NOT NULL,

    CONSTRAINT chk_course_fee
        CHECK (course_fee >= 0),

    CONSTRAINT chk_course_duration
        CHECK (duration_months > 0)
) ENGINE = InnoDB;


-- ==========================================
-- 3. ENROLLMENT TABLE
-- ==========================================

CREATE TABLE enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    marks DECIMAL(5, 2),

    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id)
        REFERENCES student(student_id),

    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id)
        REFERENCES course(course_id),

    CONSTRAINT uq_student_course
        UNIQUE (student_id, course_id),

    CONSTRAINT chk_enrollment_marks
        CHECK (marks BETWEEN 0 AND 100)
) ENGINE = InnoDB;


-- ==========================================
-- 4. VERIFY TABLE CREATION
-- ==========================================

SHOW TABLES;
