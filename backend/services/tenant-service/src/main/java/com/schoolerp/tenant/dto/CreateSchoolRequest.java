package com.schoolerp.tenant.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSchoolRequest(
        @NotBlank String name,
        @NotBlank String code,
        String board,
        String timezone
) {}
