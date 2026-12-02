# Assignment 2 – Modern Java (8–21)

## Objective

To demonstrate modern Java programming features using Streams API, functional interfaces, Optional, switch expressions and text blocks to analyze student performance and generate a formatted report.

## Implementation

A Student class was created with student ID, name and marks. The attributes are declared final to prevent reassignment, and constructor validation ensures that marks are between 0 and 100. Ten student objects are stored in an ArrayList.

## Functional Interfaces Used

**Predicate:** `Predicate<Student>` checks whether a student has scored 50 or above. Its abstract method, `test()`, returns a boolean value.

**Function:** `Function<Student, String>` transforms each Student object into a formatted string containing the student ID, name, marks and grade. Its abstract method is `apply()`.

**Consumer:** `Consumer<String>` prints the generated student performance report. Its abstract method is `accept()`.

## Stream Operations Used

- `stream()` creates a sequential stream from the student collection.
- `filter()` selects students who satisfy a specified condition.
- `count()` calculates the number of passed students.
- `mapToInt()` converts Student objects into integer marks.
- `max()` determines the highest mark.
- `average()` calculates the average mark.
- `map()` transforms student objects into formatted strings.
- `collect(Collectors.joining())` combines formatted records into a single string.
- `findFirst()` retrieves the first matching student as an Optional.

Intermediate operations are evaluated lazily when a terminal operation executes.

## Modern Java Features

**Optional:** Student searches return `Optional<Student>` instead of a potentially null reference. The `ifPresentOrElse()` method handles both successful and unsuccessful searches. The `orElse()` method provides default values for empty statistical results.

**Switch Expression:** Marks are converted into grades using a switch expression with arrow syntax. Integer division by 10 determines the appropriate grade category without requiring break statements.

**Text Blocks:** Triple double quotes are used to create a readable multiline student performance report. String formatting inserts calculated statistics and student details into the report.

## Results

| Parameter | Result |
|---|---:|
| Total students | 10 |
| Passed students | 7 |
| Failed students | 3 |
| Highest mark | 90 |
| Average mark | 62.70 |
| Existing student search | Successful |
| Missing student search | Handled safely |

## Conclusion

The assignment successfully demonstrates modern Java features for collection processing, statistical calculations, safe handling of missing values and formatted report generation. These features improve code readability and maintainability while reducing repetitive programming logic.