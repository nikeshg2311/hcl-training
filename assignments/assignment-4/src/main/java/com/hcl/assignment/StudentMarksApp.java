package com.hcl.assignment;

public class StudentMarksApp {

    public static void main(String[] args) {

        MarksAnalyzer analyzer = new MarksAnalyzer();

        int[] marks = {80, 70, 90};

        System.out.println("===== STUDENT MARKS ANALYZER =====");

        System.out.println("Subject Marks:");

        for (int i = 0; i < marks.length; i++) {

            System.out.println(
                "Subject " + (i + 1) + ": " + marks[i]
            );
        }

        int total = analyzer.calculateTotal(marks);

        double average = analyzer.calculateAverage(marks);

        int highest = analyzer.findHighest(marks);

        boolean passed = analyzer.isPassed(marks);

        System.out.println("\n===== RESULT =====");

        System.out.println("Total Marks: " + total);

        System.out.printf("Average Marks: %.2f%n", average);

        System.out.println("Highest Marks: " + highest);

        System.out.println(
            "Result: " + (passed ? "PASS" : "FAIL")
        );
    }
}