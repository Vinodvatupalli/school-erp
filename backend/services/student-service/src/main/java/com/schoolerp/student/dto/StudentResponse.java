package com.schoolerp.student.dto;

import com.schoolerp.student.domain.Student;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record StudentResponse(
        UUID id,
        UUID schoolId,
        UUID campusId,
        UUID sectionId,
        String admissionNo,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String status,
        Instant createdAt
) {
    public static StudentResponse of(Student s) {
        return new StudentResponse(s.getId(), s.getSchoolId(), s.getCampusId(), s.getSectionId(),
                s.getAdmissionNo(), s.getFirstName(), s.getLastName(), s.getDateOfBirth(), s.getStatus(), s.getCreatedAt());
    }
}
