# Assignment 1 – Functional Interfaces and Streams API

## Objective

To demonstrate Java functional programming using Predicate, Function, Consumer and the Streams API to filter, transform and display student records.

## Implementation

A Student class was created with three private attributes: student ID, name and marks. A constructor initializes these attributes, and getter methods provide access to them. Ten Student objects are stored in an ArrayList.

## Functional Interfaces Used

**1. Predicate**

Predicate is a functional interface that accepts an input and returns a boolean value. Its abstract method is `test()`.

In this assignment, `Predicate<Student>` checks whether a student's marks are greater than or equal to 50. Students satisfying the condition are selected for further processing.

**2. Function**

Function is a functional interface that accepts an input and returns a transformed result. Its abstract method is `apply()`.

In this assignment, `Function<Student, String>` converts each selected Student object into a formatted string containing the student ID, name and marks.

**3. Consumer**

Consumer is a functional interface that accepts an input, performs an operation and returns no value. Its abstract method is `accept()`.

In this assignment, `Consumer<String>` receives the formatted student details and prints them using `System.out.println()`.

## Stream Operations Used

- **stream():** Creates a sequential stream from the student collection.
- **filter():** An intermediate operation that uses Predicate to select students scoring 50 or above.
- **map():** An intermediate operation that uses Function to convert Student objects into display strings.
- **forEach():** A terminal operation that uses Consumer to print the formatted results.

The intermediate operations are evaluated lazily when the terminal operation executes. The stream pipeline processes the records without modifying the original collection.

## Results

| Parameter | Result |
|---|---:|
| Total students | 10 |
| Students scoring 50 or above | 7 |
| Students scoring below 50 | 3 |
| Compilation | Successful |
| Execution | Successful |

Boundary conditions were verified using students scoring exactly 50 and 49 marks.

## Conclusion

The assignment successfully demonstrates functional interfaces, lambda expressions and stream operations. The combination of Predicate, Function and Consumer provides a concise and readable approach to filtering, transforming and displaying collection data without explicit loops.