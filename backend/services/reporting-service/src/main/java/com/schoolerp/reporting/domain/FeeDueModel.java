package com.schoolerp.reporting.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "fee_due_models")
public class FeeDueModel {
    @Id
    @Column(name = "invoice_id")
    private UUID invoiceId;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    @Column(name = "net_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal netAmount;
    @Column(nullable = false, length = 20)
    private String status = "PENDING";
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected FeeDueModel() {}

    public FeeDueModel(UUID invoiceId, UUID tenantId, UUID schoolId, UUID studentId, BigDecimal netAmount) {
        this.invoiceId = invoiceId;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.studentId = studentId;
        this.netAmount = netAmount;
    }

    public UUID getInvoiceId() { return invoiceId; }
    public UUID getSchoolId() { return schoolId; }
    public UUID getStudentId() { return studentId; }
    public BigDecimal getNetAmount() { return netAmount; }
    public String getStatus() { return status; }
    public void markPaid() { this.status = "PAID"; this.updatedAt = Instant.now(); }
}
