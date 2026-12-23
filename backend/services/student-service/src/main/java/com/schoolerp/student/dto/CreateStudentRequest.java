package com.schoolerp.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;
import java.util.UUID;

public record CreateStudentRequest(
        @NotNull UUID schoolId,
        UUID campusId,
        UUID sectionId,
        @NotBlank String admissionNo,
        @NotBlank String firstName,
        String lastName,
        @NotNull @Past LocalDate dateOfBirth
) {}
