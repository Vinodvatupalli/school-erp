package com.schoolerp.student.event;

import com.schoolerp.common.events.EventEnvelope;
import com.schoolerp.student.domain.Student;
import java.util.Map;
import java.util.UUID;

public final class StudentEnrolled {
    private StudentEnrolled() {}

    public static EventEnvelope<Map<String, Object>> of(Student s) {
        return EventEnvelope.of(
                s.getTenantId(),
                s.getSchoolId(),
                "student.enrolled",
                Map.of(
                        "studentId", s.getId(),
                        "admissionNo", s.getAdmissionNo(),
                        "firstName", s.getFirstName(),
                        "sectionId", s.getSectionId() == null ? "" : s.getSectionId().toString()
                )
        );
    }
}
