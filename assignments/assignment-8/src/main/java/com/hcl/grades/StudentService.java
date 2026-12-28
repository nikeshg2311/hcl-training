package com.hcl.grades;

import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Optional<Grade> findGrade(long studentId) {
        return repository.findMarksById(studentId).map(Grade::fromMarks);
    }
}
