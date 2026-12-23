package com.schoolerp.user.dto;

import com.schoolerp.user.domain.AppUser;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserResponse(
        UUID id,
        UUID schoolId,
        String email,
        String fullName,
        String status,
        List<String> roles,
        Instant createdAt
) {
    public static UserResponse of(AppUser u, List<String> roles) {
        return new UserResponse(u.getId(), u.getSchoolId(), u.getEmail(), u.getFullName(), u.getStatus(), roles, u.getCreatedAt());
    }
}
