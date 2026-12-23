package com.schoolerp.hr.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "employees")
public class Employee {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;
    @Column(nullable = false, length = 80)
    private String designation;
    @Column(name = "base_salary", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseSalary;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Employee() {}

    public Employee(UUID id, UUID tenantId, UUID schoolId, String fullName, String designation, BigDecimal baseSalary) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.fullName = fullName;
        this.designation = designation;
        this.baseSalary = baseSalary;
    }

    public UUID getId() { return id; }
    public UUID getSchoolId() { return schoolId; }
    public String getFullName() { return fullName; }
    public String getDesignation() { return designation; }
    public BigDecimal getBaseSalary() { return baseSalary; }
}
