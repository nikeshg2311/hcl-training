package com.hcl.grades;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GradeController {
    private final StudentService service;

    public GradeController(StudentService service) {
        this.service = service;
    }

    @GetMapping("/students/{id}/grade")
    public ResponseEntity<Grade> grade(@PathVariable long id) {
        return ResponseEntity.of(service.findGrade(id));
    }
}
