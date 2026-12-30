package com.hcl.grades;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GradeController {
    private static final Logger log = LoggerFactory.getLogger(GradeController.class);
    private final StudentService service;

    public GradeController(StudentService service) {
        this.service = service;
    }

    @GetMapping("/students/{id}/grade")
    public ResponseEntity<Grade> grade(@PathVariable String id) {
        long studentId;
        try {
            studentId = Long.parseLong(id);
        } catch (NumberFormatException ex) {
            return invalidId();
        }
        if (studentId <= 0) {
            return invalidId();
        }
        try {
            return ResponseEntity.of(service.findGrade(studentId));
        } catch (RuntimeException ex) {
            log.error("Grade lookup failed exceptionType={}", ex.getClass().getSimpleName());
            return ResponseEntity.internalServerError().build();
        }
    }

    private ResponseEntity<Grade> invalidId() {
        log.warn("Grade lookup rejected reason=invalid_student_id");
        return ResponseEntity.badRequest().build();
    }
}
