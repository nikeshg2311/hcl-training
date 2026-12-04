package com.hcl.assignment;

public class MarksAnalyzer {

    public int calculateTotal(int[] marks) {

        int total = 0;

        for (int mark : marks) {
            total += mark;
        }

        return total;
    }

    public double calculateAverage(int[] marks) {

        int total = calculateTotal(marks);

        int subjectCount = marks.length;

        double average = (double) total / subjectCount;

        return average;
    }

    public int findHighest(int[] marks) {

        int highest = marks[0];

        for (int mark : marks) {

            if (mark > highest) {
                highest = mark;
            }
        }

        return highest;
    }

    public boolean isPassed(int[] marks) {

        for (int mark : marks) {

            if (mark < 40) {
                return false;
            }
        }

        return true;
    }
}