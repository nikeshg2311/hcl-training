package com.hcl.assignment;

public class StackTraceDemo {

    public static void main(String[] args) {

        System.out.println("===== STACK TRACE DEMONSTRATION =====");

        calculateAverage(240, 0);
    }

    public static void calculateAverage(int total, int subjectCount) {

        int average = total / subjectCount;

        System.out.println("Average: " + average);
    }
}