package com.schoolerp.exam.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "exams")
public class Exam {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(name = "max_marks", nullable = false)
    private int maxMarks = 100;
    @Column(nullable = false)
    private boolean published = false;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Exam() {}

    public Exam(UUID id, UUID tenantId, UUID schoolId, String name, int maxMarks) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.name = name;
        this.maxMarks = maxMarks;
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getSchoolId() { return schoolId; }
    public String getName() { return name; }
    public int getMaxMarks() { return maxMarks; }
    public boolean isPublished() { return published; }
    public void publish() { this.published = true; }
}
