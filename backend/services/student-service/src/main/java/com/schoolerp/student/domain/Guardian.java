package com.schoolerp.student.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "guardians")
public class Guardian {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;
    @Column(nullable = false, length = 40)
    private String relation;
    @Column(length = 30)
    private String phone;
    @Column(length = 150)
    private String email;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Guardian() {}

    public Guardian(UUID id, UUID tenantId, UUID studentId, String fullName, String relation, String phone, String email) {
        this.id = id;
        this.tenantId = tenantId;
        this.studentId = studentId;
        this.fullName = fullName;
        this.relation = relation;
        this.phone = phone;
        this.email = email;
    }

    public UUID getId() { return id; }
    public UUID getStudentId() { return studentId; }
    public String getFullName() { return fullName; }
    public String getRelation() { return relation; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
}
