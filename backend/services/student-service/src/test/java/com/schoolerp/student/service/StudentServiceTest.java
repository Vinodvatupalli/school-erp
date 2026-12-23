package com.schoolerp.student.service;

import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.Outbox;
import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.student.domain.Student;
import com.schoolerp.student.dto.CreateStudentRequest;
import com.schoolerp.student.repository.StudentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock StudentRepository students;
    @Mock Outbox outbox;
    @Mock SchoolAccess access;

    private StudentService service;
    private final UUID tenantId = UUID.randomUUID();
    private final UUID schoolId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        TenantContext.set(tenantId);
        service = new StudentService(students, outbox, access);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void createStudentChecksSchoolAccessAndEmitsEvent() {
        when(students.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));
        var req = new CreateStudentRequest(schoolId, null, null, "ADM-001", "Aarav", "Sharma", LocalDate.of(2015, 5, 10));

        var res = service.create(req);

        assertThat(res.admissionNo()).isEqualTo("ADM-001");
        verify(access).require(schoolId);
        verify(outbox).add(eq(EventTopics.STUDENT_ENROLLED), eq(res.id()), any());
    }
}
