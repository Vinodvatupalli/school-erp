package com.schoolerp.user.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "user_roles")
public class UserRole {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "user_id", nullable = false)
    private UUID userId;
    @Column(name = "role_name", nullable = false, length = 40)
    private String roleName;

    protected UserRole() {}

    public UserRole(UUID id, UUID tenantId, UUID userId, String roleName) {
        this.id = id;
        this.tenantId = tenantId;
        this.userId = userId;
        this.roleName = roleName;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getRoleName() { return roleName; }
}
