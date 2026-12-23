package com.schoolerp.fee.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "invoices")
public class Invoice {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    @Column(nullable = false, length = 150)
    private String title;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discount = BigDecimal.ZERO;
    @Column(name = "net_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal netAmount;
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    @Column(nullable = false, length = 20)
    private String status = "PENDING";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Invoice() {}

    public Invoice(UUID id, UUID tenantId, UUID schoolId, UUID studentId, String title,
                   BigDecimal amount, BigDecimal discount, LocalDate dueDate) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.studentId = studentId;
        this.title = title;
        this.amount = amount;
        this.discount = discount == null ? BigDecimal.ZERO : discount;
        this.netAmount = amount.subtract(this.discount).max(BigDecimal.ZERO);
        this.dueDate = dueDate;
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getSchoolId() { return schoolId; }
    public UUID getStudentId() { return studentId; }
    public String getTitle() { return title; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getDiscount() { return discount; }
    public BigDecimal getNetAmount() { return netAmount; }
    public LocalDate getDueDate() { return dueDate; }
    public String getStatus() { return status; }
    public void markPaid() { this.status = "PAID"; }
}
