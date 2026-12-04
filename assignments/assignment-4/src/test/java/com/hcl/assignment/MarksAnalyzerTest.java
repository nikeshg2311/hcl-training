package com.hcl.assignment;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MarksAnalyzerTest {

    MarksAnalyzer analyzer = new MarksAnalyzer();

    @Test
    void testCalculateTotal() {
        int[] marks = {80, 70, 90};
        assertEquals(240, analyzer.calculateTotal(marks));
    }

    @Test
    void testCalculateAverage() {
        int[] marks = {80, 70, 90};
        assertEquals(80.0, analyzer.calculateAverage(marks), 0.001);
    }

    @Test
    void testFindHighest() {
        int[] marks = {80, 70, 90};
        assertEquals(90, analyzer.findHighest(marks));
    }

    @Test
    void testStudentPassed() {
        int[] marks = {80, 70, 90};
        assertTrue(analyzer.isPassed(marks));
    }

    @Test
    void testStudentFailed() {
        int[] marks = {80, 35, 90};
        assertFalse(analyzer.isPassed(marks));
    }

    @Test
    void testPassingBoundary() {
        int[] marks = {40, 40, 40};
        assertTrue(analyzer.isPassed(marks));
    }
    @Test
void testFractionalAverage() {

    int[] marks = {70, 81};

    assertEquals(75.5, analyzer.calculateAverage(marks), 0.001);
}
}