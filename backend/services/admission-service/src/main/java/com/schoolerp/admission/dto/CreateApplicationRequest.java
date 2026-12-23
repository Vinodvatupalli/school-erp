package com.schoolerp.admission.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;
import java.util.UUID;

public record CreateApplicationRequest(
        @NotNull UUID schoolId,
        @NotBlank String firstName,
        String lastName,
        @NotNull @Past LocalDate dateOfBirth,
        @NotBlank String grade,
        @NotBlank String guardianName
) {}
