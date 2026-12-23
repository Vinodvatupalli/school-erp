package com.schoolerp.common.security;

import com.schoolerp.common.web.ForbiddenOperationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;
import java.util.UUID;

public class SchoolAccess {

    public void require(UUID schoolId) {
        if (schoolId == null) {
            throw new ForbiddenOperationException("schoolId is required");
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            boolean isPlatformOrSchoolAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_PLATFORM_ADMIN")
                            || a.getAuthority().equals("ROLE_SCHOOL_ADMIN"));
            if (isPlatformOrSchoolAdmin) {
                return;
            }
        }
        Set<UUID> allowed = TenantContext.schoolIds();
        if (!allowed.isEmpty() && !allowed.contains(schoolId)) {
            throw new ForbiddenOperationException("Access denied for school " + schoolId);
        }
    }
}
