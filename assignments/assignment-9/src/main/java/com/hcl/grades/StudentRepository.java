package com.hcl.grades;

import java.util.Optional;

public interface StudentRepository {
    Optional<Integer> findMarksById(long studentId);
}
