package com.schoolerp.user.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "users")
public class AppUser {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(nullable = false, length = 150)
    private String email;
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;
    @Column(name = "keycloak_id", length = 80)
    private String keycloakId;
    @Column(nullable = false, length = 20)
    private String status = "INVITED";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected AppUser() {}

    public AppUser(UUID id, UUID tenantId, UUID schoolId, String email, String fullName) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.email = email;
        this.fullName = fullName;
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getSchoolId() { return schoolId; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public String getStatus() { return status; }
    public void deactivate() { this.status = "DEACTIVATED"; }
    public Instant getCreatedAt() { return createdAt; }
}
