package com.schoolerp.student.service;

import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.Outbox;
import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.common.web.ResourceNotFoundException;
import com.schoolerp.student.domain.Student;
import com.schoolerp.student.dto.CreateStudentRequest;
import com.schoolerp.student.dto.StudentResponse;
import com.schoolerp.student.event.StudentEnrolled;
import com.schoolerp.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class StudentService {

    private final StudentRepository students;
    private final Outbox outbox;
    private final SchoolAccess access;

    public StudentService(StudentRepository students, Outbox outbox, SchoolAccess access) {
        this.students = students;
        this.outbox = outbox;
        this.access = access;
    }

    @Transactional
    public StudentResponse create(CreateStudentRequest req) {
        access.require(req.schoolId());
        var student = students.save(Student.from(TenantContext.require(), req));
        outbox.add(EventTopics.STUDENT_ENROLLED, student.getId(), StudentEnrolled.of(student));
        return StudentResponse.of(student);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> list(UUID sectionId) {
        if (sectionId != null) {
            return students.findBySectionIdOrderByFirstNameAsc(sectionId).stream()
                    .map(StudentResponse::of)
                    .toList();
        }
        return students.findByTenantIdOrderByCreatedAtDesc(TenantContext.require()).stream()
                .map(StudentResponse::of)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse get(UUID id) {
        return students.findById(id)
                .map(StudentResponse::of)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }
}
