package com.schoolerp.attendance.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "attendance")
public class AttendanceRecord {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "section_id", nullable = false)
    private UUID sectionId;
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    @Column(name = "att_date", nullable = false)
    private LocalDate attDate;
    @Column(nullable = false, length = 20)
    private String status;
    @Column(name = "marked_at", nullable = false)
    private Instant markedAt = Instant.now();

    protected AttendanceRecord() {}

    public AttendanceRecord(UUID id, UUID tenantId, UUID schoolId, UUID sectionId, UUID studentId, LocalDate attDate, String status) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.sectionId = sectionId;
        this.studentId = studentId;
        this.attDate = attDate;
        this.status = status;
    }

    public UUID getId() { return id; }
    public UUID getStudentId() { return studentId; }
    public LocalDate getAttDate() { return attDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; this.markedAt = Instant.now(); }
}
