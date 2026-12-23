package com.schoolerp.student.domain;

import com.schoolerp.student.dto.CreateStudentRequest;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "students")
public class Student {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "school_id", nullable = false)
    private UUID schoolId;

    @Column(name = "campus_id")
    private UUID campusId;

    @Column(name = "section_id")
    private UUID sectionId;

    @Column(name = "admission_no", nullable = false, length = 30)
    private String admissionNo;

    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;

    @Column(name = "last_name", length = 80)
    private String lastName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Version
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Student() {}

    public static Student from(UUID tenantId, CreateStudentRequest req) {
        var s = new Student();
        s.id = UUID.randomUUID();
        s.tenantId = tenantId;
        s.schoolId = req.schoolId();
        s.campusId = req.campusId();
        s.sectionId = req.sectionId();
        s.admissionNo = req.admissionNo();
        s.firstName = req.firstName();
        s.lastName = req.lastName();
        s.dateOfBirth = req.dateOfBirth();
        return s;
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getSchoolId() { return schoolId; }
    public UUID getCampusId() { return campusId; }
    public UUID getSectionId() { return sectionId; }
    public String getAdmissionNo() { return admissionNo; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
