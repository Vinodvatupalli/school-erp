package com.schoolerp.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public record CreateUserRequest(
        @NotNull UUID schoolId,
        @NotBlank @Email String email,
        @NotBlank String fullName,
        List<String> roles
) {}
