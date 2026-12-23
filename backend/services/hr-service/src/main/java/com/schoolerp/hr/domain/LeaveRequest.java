package com.schoolerp.hr.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "leaves")
public class LeaveRequest {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;
    @Column(name = "from_date", nullable = false)
    private LocalDate fromDate;
    @Column(name = "to_date", nullable = false)
    private LocalDate toDate;
    @Column(length = 250)
    private String reason;
    @Column(nullable = false, length = 20)
    private String status = "PENDING";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected LeaveRequest() {}

    public LeaveRequest(UUID id, UUID tenantId, UUID schoolId, UUID employeeId, LocalDate fromDate, LocalDate toDate, String reason) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.employeeId = employeeId;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
    }

    public UUID getId() { return id; }
    public UUID getEmployeeId() { return employeeId; }
    public LocalDate getFromDate() { return fromDate; }
    public LocalDate getToDate() { return toDate; }
    public String getStatus() { return status; }
}
