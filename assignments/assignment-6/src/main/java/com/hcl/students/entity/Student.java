package com.hcl.students.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254, unique = true)
    private String email;

    @Column(nullable = false, length = 100)
    private String course;

    protected Student() {}

    public Student(String name, String email, String course) {
        update(name, email, course);
    }

    public void update(String name, String email, String course) {
        this.name = name.strip();
        this.email = email.toLowerCase(java.util.Locale.ROOT);
        this.course = course.strip();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCourse() { return course; }
}
