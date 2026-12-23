package com.schoolerp.tenant.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "schools")
public class School {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(length = 50)
    private String board;

    @Column(nullable = false, length = 60)
    private String timezone = "Asia/Kolkata";

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected School() {}

    public School(UUID id, UUID tenantId, String name, String code, String board, String timezone) {
        this.id = id;
        this.tenantId = tenantId;
        this.name = name;
        this.code = code;
        this.board = board;
        if (timezone != null && !timezone.isBlank()) {
            this.timezone = timezone;
        }
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public String getName() { return name; }
    public String getCode() { return code; }
    public String getBoard() { return board; }
    public String getTimezone() { return timezone; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
