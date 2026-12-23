package com.schoolerp.tenant.dto;

import com.schoolerp.tenant.domain.School;

import java.time.Instant;
import java.util.UUID;

public record SchoolResponse(
        UUID id,
        UUID tenantId,
        String name,
        String code,
        String board,
        String timezone,
        String status,
        Instant createdAt
) {
    public static SchoolResponse of(School s) {
        return new SchoolResponse(s.getId(), s.getTenantId(), s.getName(), s.getCode(),
                s.getBoard(), s.getTimezone(), s.getStatus(), s.getCreatedAt());
    }
}
