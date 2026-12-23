package com.schoolerp.academic.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "classes")
public class SchoolClass {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;
    @Column(nullable = false, length = 60)
    private String name;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected SchoolClass() {}

    public SchoolClass(UUID id, UUID tenantId, UUID schoolId, String academicYear, String name) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.academicYear = academicYear;
        this.name = name;
    }

    public UUID getId() { return id; }
    public UUID getSchoolId() { return schoolId; }
    public String getAcademicYear() { return academicYear; }
    public String getName() { return name; }
    public Instant getCreatedAt() { return createdAt; }
}
