package com.schoolerp.tenant.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCampusRequest(
        @NotBlank String name,
        String address,
        String city
) {}
