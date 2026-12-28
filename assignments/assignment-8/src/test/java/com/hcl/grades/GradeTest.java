package com.hcl.grades;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GradeTest {
    @ParameterizedTest(name = "{0} marks gives {1}")
    @CsvSource({
        "0, FAIL",
        "49, FAIL",
        "50, PASS",
        "74, PASS",
        "75, DISTINCTION",
        "100, DISTINCTION"
    })
    void classifiesBoundaryMarks(int marks, Grade expected) {
        assertEquals(expected, Grade.fromMarks(marks));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101})
    void rejectsOutOfRangeMarks(int marks) {
        assertThrows(IllegalArgumentException.class, () -> Grade.fromMarks(marks));
    }
}
