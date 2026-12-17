package com.hcl.students.service;

import com.hcl.students.dto.*;
import com.hcl.students.entity.Student;
import com.hcl.students.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class StudentService {
    private final StudentRepository students;

    public StudentService(StudentRepository students) {
        this.students = students;
    }

    public StudentResponse create(StudentRequest request) {
        return response(students.save(new Student(request.name(), request.email(), request.course())));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> list() {
        return students.findAll(Sort.by("id")).stream().map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse get(long id) {
        return response(find(id));
    }

    public StudentResponse replace(long id, StudentRequest request) {
        Student student = find(id);
        student.update(request.name(), request.email(), request.course());
        return response(student);
    }

    public StudentResponse patch(long id, StudentPatch patch) {
        Student student = find(id);
        student.update(patch.name == null ? student.getName() : patch.name,
                patch.email == null ? student.getEmail() : patch.email,
                patch.course == null ? student.getCourse() : patch.course);
        return response(student);
    }

    public void delete(long id) {
        students.delete(find(id));
    }

    private Student find(long id) {
        return students.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student " + id + " was not found"));
    }

    private StudentResponse response(Student student) {
        return new StudentResponse(student.getId(), student.getName(), student.getEmail(), student.getCourse());
    }
}
