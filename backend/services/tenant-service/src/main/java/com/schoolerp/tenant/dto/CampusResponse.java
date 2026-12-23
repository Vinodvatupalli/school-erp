package com.schoolerp.tenant.dto;

import com.schoolerp.tenant.domain.Campus;

import java.time.Instant;
import java.util.UUID;

public record CampusResponse(
        UUID id,
        UUID schoolId,
        String name,
        String address,
        String city,
        Instant createdAt
) {
    public static CampusResponse of(Campus c) {
        return new CampusResponse(c.getId(), c.getSchoolId(), c.getName(),
                c.getAddress(), c.getCity(), c.getCreatedAt());
    }
}
