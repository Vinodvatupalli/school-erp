package com.schoolerp.user.service;

import com.schoolerp.common.events.EventEnvelope;
import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.Outbox;
import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.common.web.ResourceNotFoundException;
import com.schoolerp.user.domain.AppUser;
import com.schoolerp.user.domain.UserRole;
import com.schoolerp.user.dto.CreateUserRequest;
import com.schoolerp.user.dto.UpdateRolesRequest;
import com.schoolerp.user.dto.UserResponse;
import com.schoolerp.user.repository.AppUserRepository;
import com.schoolerp.user.repository.UserRoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class UserService {

    private final AppUserRepository users;
    private final UserRoleRepository roles;
    private final SchoolAccess access;
    private final Outbox outbox;

    public UserService(AppUserRepository users, UserRoleRepository roles, SchoolAccess access, Outbox outbox) {
        this.users = users;
        this.roles = roles;
        this.access = access;
        this.outbox = outbox;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list(UUID schoolId) {
        access.require(schoolId);
        return users.findBySchoolIdOrderByCreatedAtDesc(schoolId).stream()
                .map(u -> UserResponse.of(u, roles.findByUserId(u.getId()).stream().map(UserRole::getRoleName).toList()))
                .toList();
    }

    @Transactional
    public UserResponse invite(CreateUserRequest req) {
        access.require(req.schoolId());
        UUID tenantId = TenantContext.require();
        var user = users.save(new AppUser(UUID.randomUUID(), tenantId, req.schoolId(), req.email(), req.fullName()));
        List<String> roleNames = req.roles() == null ? List.of() : req.roles();
        for (String role : roleNames) {
            roles.save(new UserRole(UUID.randomUUID(), tenantId, user.getId(), role));
        }
        outbox.add(EventTopics.AUDIT_RECORDED, user.getId(),
                EventEnvelope.of(tenantId, req.schoolId(), "user.invited", Map.of("userId", user.getId(), "email", user.getEmail())));
        return UserResponse.of(user, roleNames);
    }

    @Transactional
    public UserResponse updateRoles(UUID userId, UpdateRolesRequest req) {
        UUID tenantId = TenantContext.require();
        var user = users.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        access.require(user.getSchoolId());
        roles.deleteByUserId(userId);
        for (String role : req.roles()) {
            roles.save(new UserRole(UUID.randomUUID(), tenantId, userId, role));
        }
        outbox.add(EventTopics.AUDIT_RECORDED, userId,
                EventEnvelope.of(tenantId, user.getSchoolId(), "user.roles_updated", Map.of("userId", userId, "roles", req.roles())));
        return UserResponse.of(user, req.roles());
    }
}
