# Database Normalization

## Assignment 5 – SQL and Database

### 1. Introduction

The Course Enrollment Management System uses a relational database named `assignment5_course_db` to manage student information, course details and enrollment records.

Database normalization is applied to reduce data redundancy, prevent data anomalies and maintain data integrity.

### 2. Unnormalized Form (UNF)

Consider an initial design where student details, course details and enrollment information are stored together in a single record.

A student may enroll in multiple courses, resulting in repeating groups of course names, course fees and marks.

Problems with this design include:

- Repetition of student and course information.
- Difficulty updating course details.
- Insertion, update and deletion anomalies.
- Increased risk of inconsistent data.

### 3. First Normal Form (1NF)

A table satisfies 1NF when each column contains atomic values and there are no repeating groups.

To achieve 1NF:

- Each enrollment is represented as a separate row.
- Each column stores a single value.
- Every record can be uniquely identified.

However, student and course details may still be repeated across multiple enrollment records.

### 4. Second Normal Form (2NF)

A table satisfies 2NF when it is in 1NF and every non-key attribute depends on the entire candidate key.

In a combined enrollment relation, the student ID and course ID can form a composite candidate key when each student can enroll in a particular course only once.

Student information depends on the student ID, while course information depends on the course ID.

To eliminate partial dependencies, the database is divided into three tables:

#### Student

- student_id – Primary Key
- student_name
- department
- email
- admission_date

#### Course

- course_id – Primary Key
- course_name
- category
- course_fee
- duration_months

#### Enrollment

- enrollment_id – Primary Key
- student_id – Foreign Key
- course_id – Foreign Key
- enrollment_date
- marks

The enrollment table connects students and courses without repeatedly storing their descriptive information.

### 5. Third Normal Form (3NF)

A table satisfies 3NF when it is in 2NF and contains no transitive dependencies of non-key attributes on candidate keys.

In the implemented database:

- Student attributes describe the corresponding student.
- Course attributes describe the corresponding course.
- Enrollment attributes describe the corresponding enrollment.
- Student and course details are maintained in their respective tables.

Under the assumed business rules, no additional transitive dependencies exist among the non-key attributes.

Therefore, the database design satisfies 3NF.

### 6. Entity Relationships

The database contains two one-to-many relationships:

- Student to Enrollment: One student can have multiple enrollments.
- Course to Enrollment: One course can have multiple student enrollments.

The Enrollment table acts as a junction table that resolves the many-to-many relationship between students and courses.

### 7. Database Constraints

The implemented database contains:

| Constraint Type | Count |
|---|---:|
| PRIMARY KEY | 3 |
| FOREIGN KEY | 2 |
| UNIQUE | 2 |
| CHECK | 3 |
| Total | 10 |

These constraints support entity integrity, referential integrity and valid data entry.

### 8. Database Validation

The database was validated using MySQL Workbench.

| Validation | Result |
|---|---:|
| Total students | 10 |
| Total courses | 5 |
| Total enrollments | 15 |
| Students without enrollments | 2 |
| Orphan student references | 0 |
| Orphan course references | 0 |
| Duplicate emails | 0 |
| Duplicate enrollments | 0 |
| Invalid marks | 0 |
| Invalid course fees | 0 |

Final database validation: **PASS**

### 9. ER Diagram

The database design is available in the following files:

- `design/course-enrollment-schema.mwb`
- `design/course-enrollment-schema.png`

### 10. Conclusion

The Course Enrollment Management System uses a normalized relational database design up to Third Normal Form (3NF). Separating student, course and enrollment information reduces redundancy, improves maintainability and supports consistent data management.