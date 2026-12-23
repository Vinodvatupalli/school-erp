package com.schoolerp.admission.dto;

import com.schoolerp.admission.domain.AdmissionApplication;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        UUID schoolId,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String grade,
        String guardianName,
        String status,
        Instant createdAt
) {
    public static ApplicationResponse of(AdmissionApplication a) {
        return new ApplicationResponse(a.getId(), a.getSchoolId(), a.getFirstName(), a.getLastName(),
                a.getDateOfBirth(), a.getGrade(), a.getGuardianName(), a.getStatus(), a.getCreatedAt());
    }
}
