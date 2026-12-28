package com.hcl.grades;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class StudentServiceTest {
    private final StudentRepository repository = mock(StudentRepository.class);
    private final StudentService service = new StudentService(repository);

    @Test
    void convertsStoredMarksToGrade() {
        when(repository.findMarksById(17)).thenReturn(Optional.of(62));

        assertEquals(Optional.of(Grade.PASS), service.findGrade(17));
        verify(repository).findMarksById(17);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void missingStudentHasNoGrade() {
        when(repository.findMarksById(99)).thenReturn(Optional.empty());

        assertEquals(Optional.empty(), service.findGrade(99));
        verify(repository).findMarksById(99);
        verifyNoMoreInteractions(repository);
    }
}
