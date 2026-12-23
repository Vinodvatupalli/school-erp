package com.schoolerp.admission.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "applications")
public class AdmissionApplication {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;
    @Column(name = "last_name", length = 80)
    private String lastName;
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    @Column(nullable = false, length = 30)
    private String grade;
    @Column(name = "guardian_name", nullable = false, length = 120)
    private String guardianName;
    @Column(nullable = false, length = 20)
    private String status = "SUBMITTED";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected AdmissionApplication() {}

    public AdmissionApplication(UUID id, UUID tenantId, UUID schoolId, String firstName, String lastName,
                                LocalDate dateOfBirth, String grade, String guardianName) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.grade = grade;
        this.guardianName = guardianName;
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getSchoolId() { return schoolId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getGrade() { return grade; }
    public String getGuardianName() { return guardianName; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    public void approve() {
        if ("APPROVED".equals(this.status)) {
            throw new IllegalArgumentException("Application already approved");
        }
        this.status = "APPROVED";
    }
}
