# Assessment 2 – Question 1

## Student Performance Analytics and Management System

**Assessment Title:** Modern Java Programming, Database Connectivity and SQL Implementation  
**Question:** 1 – Java Application Development  
**Maximum Marks:** 50  
**Technology:** Java 21  
**IDE:** Visual Studio Code

## 1. Project Overview

The Student Performance Analytics and Management System is a console-based Java application developed to maintain student academic records and generate performance analytics using modern Java programming features.

The application demonstrates functional programming, Streams API, lambda expressions, method references, immutable collections, Optional, Comparator and asynchronous programming using CompletableFuture.

## 2. Objectives

- Maintain student academic records.
- Perform student performance analysis using Streams API.
- Identify high-performing students and academic toppers.
- Generate department-wise performance statistics.
- Handle unavailable student records using Optional.
- Generate performance reports asynchronously.
- Ensure data validity through input validation and exception handling.

## 3. Project Structure

```text
question-1/
├── src/
│   ├── Student.java
│   ├── StudentDataset.java
│   ├── PerformanceAnalytics.java
│   └── StudentPerformanceApp.java
├── evidence/
└── README.md
```

## 4. Class Responsibilities

| Class | Responsibility |
|---|---|
| Student.java | Immutable student model, attributes, validation and marks calculations |
| StudentDataset.java | Provides 10 initial student records |
| PerformanceAnalytics.java | Implements functional programming, Streams and report generation |
| StudentPerformanceApp.java | Interactive menu, user input and record management |

## 5. Implemented Functionalities

1. Display all student records.
2. Add new student records.
3. Filter students scoring more than 75%.
4. Calculate overall average marks.
5. Identify the highest-scoring student.
6. Group students by department.
7. Sort students based on total marks.
8. Search student records using Optional.
9. Generate department-wise performance reports.
10. Generate asynchronous performance reports using CompletableFuture.

Additional functionalities include duplicate ID prevention, input validation, exception handling and deterministic sorting for equal total marks.

## 6. Modern Java Features

| Feature | Implementation |
|---|---|
| Lambda expressions | Filtering, report generation and collection processing |
| Predicate | Filtering students scoring above 75% |
| Method references | Student getters and output operations |
| Streams API | Filtering, mapping, sorting and aggregation |
| Collectors.groupingBy() | Department-wise student grouping |
| mapToDouble() | Conversion of student average marks into DoubleStream |
| average() | Overall and department-wise average calculation |
| Comparator | Descending total marks and ascending ID tie-breaking |
| Optional | Student search and topper identification |
| List.of() | Immutable initial dataset |
| List.copyOf() | Immutable snapshot for asynchronous reporting |
| Stream.toList() | Unmodifiable analytics results |
| CompletableFuture | Background performance report generation |
| Modern switch | Arrow-based menu control flow |

## 7. Initial Student Dataset

| ID | Name | Department | Semester | Subject 1 | Subject 2 | Subject 3 | Total | Percentage |
|---|---|---|---|---|---|---|---|---|
| 101 | Arun | IT | 6 | 85 | 90 | 80 | 255 | 85% |
| 102 | Priya | CSE | 6 | 95 | 92 | 98 | 285 | 95% |
| 103 | Kumar | ECE | 4 | 65 | 70 | 60 | 195 | 65% |
| 104 | Divya | IT | 6 | 78 | 82 | 80 | 240 | 80% |
| 105 | Ajay | MECH | 4 | 55 | 60 | 65 | 180 | 60% |
| 106 | Kavya | CSE | 6 | 88 | 85 | 91 | 264 | 88% |
| 107 | Rahul | ECE | 4 | 72 | 75 | 78 | 225 | 75% |
| 108 | Sneha | IT | 6 | 92 | 94 | 90 | 276 | 92% |
| 109 | Manoj | MECH | 4 | 68 | 72 | 70 | 210 | 70% |
| 110 | Anitha | CSE | 6 | 80 | 85 | 87 | 252 | 84% |

## 8. Performance Analytics Results

### Overall Statistics

| Metric | Result |
|---|---|
| Total students | 10 |
| Total departments | 4 |
| Combined total marks | 2382 |
| Overall average marks | 79.40 |
| Students above 75% | 6 |
| Overall topper | Priya |
| Highest total marks | 285/300 |
| Highest percentage | 95% |

### Top Three Students

| Position | Student | Total Marks | Percentage |
|---|---|---|---|
| 1 | Priya | 285 | 95% |
| 2 | Sneha | 276 | 92% |
| 3 | Kavya | 264 | 88% |

### Department-wise Performance

| Department | Students | Average | Above 75% | Topper | Top Total |
|---|---|---|---|---|---|
| CSE | 3 | 89.00 | 3 | Priya | 285 |
| ECE | 2 | 70.00 | 0 | Rahul | 225 |
| IT | 3 | 85.67 | 3 | Sneha | 276 |
| MECH | 2 | 65.00 | 0 | Manoj | 210 |

## 9. Asynchronous Report Generation

CompletableFuture.supplyAsync() is used to generate performance reports on a background worker thread.

An immutable snapshot of student records is created using List.copyOf() before scheduling the asynchronous operation.

The main thread continues executing its statements and retrieves the completed report using join().

Observed execution:

- Main thread: main
- Worker thread: ForkJoinPool.commonPool-worker-1
- Report generation: Successful

The worker thread name may vary depending on the Java runtime.

## 10. Testing and Validation

| Test | Result |
|---|---|
| Application compilation and launch | PASS |
| Display 10 initial student records | PASS |
| Filter students above 75% | PASS |
| Exclude student scoring exactly 75% | PASS |
| Overall average calculation | PASS |
| Highest scoring student identification | PASS |
| Department-wise grouping | PASS |
| Descending total marks sorting | PASS |
| Existing student search – ID 102 | PASS |
| Nonexistent student search – ID 999 | Executed; output evidence not retained |
| Department-wise performance report | PASS |
| CompletableFuture report generation | PASS |
| Add new student – ID 111 | PASS |
| Duplicate student ID prevention | PASS |
| Invalid marks rejection | Implemented; execution output not verified |
| Equal marks sorting by student ID | PASS |
| Application exit | PASS |
| Immutable collection concept validation using JShell | PASS |

During record management testing, a new student named Karthik was added with ID 111 and a total of 255 marks. The student count increased to 11.

Duplicate ID 111 was rejected successfully. Arun and Karthik, both scoring 255 marks, were correctly ordered by ascending student ID.

Immutable collection behaviour was independently demonstrated using JShell. This was a concept-level validation rather than a direct test of application classes.

## 11. Compilation and Execution

Requirements:

- JDK 21
- Visual Studio Code or any Java-compatible IDE
- PowerShell or command-line terminal

Compile:

```powershell
javac .\src\*.java
```

Execute:

```powershell
java -cp src StudentPerformanceApp
```

No external dependencies are required.

## 12. Evaluation Criteria Coverage

| Evaluation Criteria | Maximum Marks | Implementation |
|---|---|---|
| Class design and student record management | 8 | Student model, dataset and record addition |
| Lambda expressions and functional interfaces | 8 | Predicate, lambda expressions and method references |
| Streams API and Collectors | 12 | Filtering, aggregation, grouping and sorting |
| Optional, sorting and immutable collections | 7 | Optional, Comparator, List.of() and List.copyOf() |
| CompletableFuture implementation | 7 | Asynchronous performance report |
| Output and code quality | 8 | Modular classes, formatted output and validation |
| Total | 50 | All required features implemented |

## 13. Design Decisions and Limitations

- Each subject carries a maximum of 100 marks.
- Semester values are restricted to 1–8.
- Student records are maintained in memory.
- Newly added records are not persisted after application restart.
- The application uses standalone Java classes without Maven or Gradle.
- Database connectivity