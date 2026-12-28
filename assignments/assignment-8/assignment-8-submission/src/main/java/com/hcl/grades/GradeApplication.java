package com.hcl.grades;

import java.util.Map;
import java.util.Optional;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GradeApplication {
    public static void main(String[] args) {
        SpringApplication.run(GradeApplication.class, args);
    }

    @Bean
    StudentRepository studentRepository() {
        var marks = Map.of(1L, 75, 2L, 50, 3L, 49);
        return id -> Optional.ofNullable(marks.get(id));
    }
}
