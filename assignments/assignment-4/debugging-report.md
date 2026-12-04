# Assignment 4 — Debugging Report

## 1. Project Information

- **Project Name:** Student Marks Analyzer
- **Assignment:** Maven, IDE, and Debugging
- **Language:** Java 21
- **Build Tool:** Apache Maven
- **IDE:** Visual Studio Code
- **Testing Framework:** JUnit Jupiter 5.11.4
- **Packaging Type:** JAR

## 2. Objective

The objective of this assignment is to understand Maven project structure, dependency management, build lifecycle phases, automated unit testing, IDE-based debugging, and stack trace analysis.

## 3. Logical Defect Identification

An intentional logical defect was introduced in the `calculateAverage()` method of the `MarksAnalyzer.java` class.

### Defective Code

```java
double average = total / (subjectCount + 1);
```

### Input Data

- Subject 1: 80
- Subject 2: 70
- Subject 3: 90
- Total Marks: 240
- Number of Subjects: 3

### Expected and Actual Results

| Parameter | Expected | Actual |
|---|---:|---:|
| Total Marks | 240 | 240 |
| Average Marks | 80.00 | 60.00 |
| Highest Marks | 90 | 90 |
| Result | PASS | PASS |

The application compiled and executed without a runtime exception, but it produced an incorrect average. Therefore, the defect was classified as a logical error.

## 4. Defect Detection Using JUnit

Six initial unit tests were created using JUnit Jupiter.

The Maven test phase was executed using:

```powershell
mvn clean test
```

### Initial Test Results

- Tests executed: 6
- Tests passed: 5
- Tests failed: 1
- Errors: 0
- Skipped: 0
- Build status: BUILD FAILURE

The `testCalculateAverage()` method failed with the following assertion error:

```text
org.opentest4j.AssertionFailedError:
expected: <80.0> but was: <60.0>
```

The failed assertion was reported at line 19 of `MarksAnalyzerTest.java`.

This confirmed that the average calculation was incorrect.

## 5. IDE-Based Debugging Procedure

The Java debugger in Visual Studio Code was used to investigate the logical defect.

The following steps were performed:

1. Opened `MarksAnalyzer.java`.
2. Set a breakpoint at line 22, containing the average calculation.
3. Started debugging through the main method of `StudentMarksApp.java`.
4. Observed the program pause at the breakpoint.
5. Inspected the local variables.
6. Used Step Over (F10) to execute the defective statement.
7. Observed the calculated average at line 24.

### Variable Inspection

| Variable | Observed Value |
|---|---|
| marks | Integer array containing 3 elements |
| total | 240 |
| subjectCount | 3 |
| average | 60.0 |

The debugger confirmed that the total and subject count were correct, but the average calculation was incorrect.

## 6. Root Cause Analysis

The calculation incorrectly added one to the subject count.

Instead of dividing 240 by 3, the program divided 240 by 4, resulting in an incorrect average of 60.0.

Additionally, both operands were integers, which could cause the fractional part of an average to be discarded.

## 7. Defect Correction

The defective statement was replaced with:

```java
double average = (double) total / subjectCount;
```

The unnecessary addition was removed, and explicit type casting was introduced to preserve decimal precision.

### Corrected Debugger Results

| Variable | Before Correction | After Correction |
|---|---:|---:|
| total | 240 | 240 |
| subjectCount | 3 | 3 |
| average | 60.0 | 80.0 |

The corrected result was verified by executing the application again through the debugger.

## 8. Regression Testing

An additional test case was introduced to verify fractional average calculation.

```java
@Test
void testFractionalAverage() {
    int[] marks = {70, 81};
    assertEquals(75.5, analyzer.calculateAverage(marks), 0.001);
}
```

### Final Test Results

| Test Case | Result |
|---|---|
| testCalculateTotal | PASS |
| testCalculateAverage | PASS |
| testFindHighest | PASS |
| testStudentPassed | PASS |
| testStudentFailed | PASS |
| testPassingBoundary | PASS |
| testFractionalAverage | PASS |

- Tests executed: 7
- Tests passed: 7
- Failures: 0
- Errors: 0
- Skipped: 0
- Build status: BUILD SUCCESS

All seven automated tests passed after the correction.

## 9. Stack Trace Analysis

A separate Java class named `StackTraceDemo.java` was created to demonstrate a runtime exception.

The program intentionally passed zero as the subject count:

```java
calculateAverage(240, 0);
```

### Observed Stack Trace

```text
Exception in thread "main" java.lang.ArithmeticException: / by zero
    at com.hcl.assignment.StackTraceDemo.calculateAverage(StackTraceDemo.java:14)
    at com.hcl.assignment.StackTraceDemo.main(StackTraceDemo.java:9)
```

### Exception Analysis

| Component | Description |
|---|---|
| Exception Type | java.lang.ArithmeticException |
| Exception Message | / by zero |
| Source Class | StackTraceDemo |
| Source Method | calculateAverage() |
| Source Line | 14 |
| Calling Method | main() |
| Caller Line | 9 |
| Root Cause | Integer division by zero |

### Next Debugging Step

Set a breakpoint at line 14 of `StackTraceDemo.java` and inspect the values of `total` and `subjectCount`.

Trace the method call back to line 9 to determine why zero was passed as the subject count.

### Recommended Correction

Validate the subject count before performing division.

```java
public static void calculateAverage(int total, int subjectCount) {

    if (subjectCount <= 0) {
        System.out.println("Invalid subject count.");
        return;
    }

    double average = (double) total / subjectCount;

    System.out.println("Average: " + average);
}
```

The original exception demonstration is intentionally retained to allow the stack trace to be reproduced.

## 10. Final Maven Build

The final build was executed using:

```powershell
mvn clean package
```

### Build Results

- Java source files compiled: 3
- Test source files compiled: 1
- Tests executed: 7
- Failures: 0
- Errors: 0
- Build duration: 10.939 seconds
- Build status: BUILD SUCCESS

### Generated Artifact

```text
target/student-marks-analyzer-1.0-SNAPSHOT.jar
```

## 11. Limitations

The Student Marks Analyzer assumes a non-empty array of valid marks. Comprehensive input validation is outside the scope of this demonstration.

The separate StackTraceDemo class intentionally generates an exception for educational purposes.

## 12. Learning Outcomes

- Understood the standard Maven directory structure.
- Configured external dependencies using pom.xml.
- Executed Maven compile, test, and package phases.
- Implemented automated unit tests using JUnit Jupiter.
- Used breakpoints and local variable inspection.
- Performed step-over debugging.
- Identified and corrected logical defects.
- Understood integer division and explicit type casting.
- Analyzed runtime exceptions and Java stack traces.
- Performed regression testing and generated a JAR artifact.

## 13. Conclusion

The assignment successfully demonstrated Maven dependency management, automated testing, IDE-based debugging, logical defect correction, and stack trace analysis. The corrected application passed all seven unit tests and was successfully packaged into a JAR file.