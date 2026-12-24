package com.schoolerp.student.controller;

import com.schoolerp.student.dto.CreateStudentRequest;
import com.schoolerp.student.dto.StudentResponse;
import com.schoolerp.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody CreateStudentRequest req) {
        return service.create(req);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','TEACHER','ACCOUNTANT','PLATFORM_ADMIN')")
    public List<StudentResponse> list(@RequestParam(required = false) UUID sectionId) {
    	System.out.println("***** All students............");
        return service.list(sectionId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','TEACHER','PARENT','STUDENT','ACCOUNTANT','PLATFORM_ADMIN')")
    public StudentResponse get(@PathVariable UUID id) {
        return service.get(id);
    }
}
