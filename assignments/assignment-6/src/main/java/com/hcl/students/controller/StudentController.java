package com.hcl.students.controller;

import com.hcl.students.dto.*;
import com.hcl.students.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(value = "/api/students", produces = "application/json")
@Tag(name = "Students")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Register a student", description = "Email addresses are unique ignoring case.")
    @ApiResponse(responseCode = "201", description = "Created. Location identifies the student.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request body or ID",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Email already registered",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse student = service.create(request);
        return ResponseEntity.created(URI.create("/api/students/" + student.id())).body(student);
    }

    @GetMapping
    @Operation(summary = "List all students in ID order")
    public List<StudentResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a student by ID")
    @ApiResponse(responseCode = "200", description = "Student found", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request body or ID",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public StudentResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace all fields of an existing student")
    @ApiResponse(responseCode = "200", description = "Student replaced", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request body or ID",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Email already registered",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public StudentResponse replace(@PathVariable long id, @Valid @RequestBody StudentRequest request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update selected fields", description = "Omitted fields keep their values.")
    @ApiResponse(responseCode = "200", description = "Student updated", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid request body or ID",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Email already registered",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public StudentResponse patch(@PathVariable long id, @Valid @RequestBody StudentPatch request) {
        return service.patch(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student")
    @ApiResponse(responseCode = "204", description = "Deleted", content = @Content)
    @ApiResponse(responseCode = "400", description = "Invalid request body or ID",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Student not found",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
