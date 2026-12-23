package com.schoolerp.fee.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "invoice_id", nullable = false)
    private UUID invoiceId;
    @Column(nullable = false, length = 40)
    private String provider;
    @Column(name = "external_ref", unique = true, length = 100)
    private String externalRef;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 20)
    private String status = "CREATED";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Payment() {}

    public Payment(UUID id, UUID tenantId, UUID schoolId, UUID invoiceId, String provider, String externalRef, BigDecimal amount, String status) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.invoiceId = invoiceId;
        this.provider = provider;
        this.externalRef = externalRef;
        this.amount = amount;
        this.status = status;
    }

    public UUID getId() { return id; }
    public UUID getInvoiceId() { return invoiceId; }
    public String getProvider() { return provider; }
    public String getExternalRef() { return externalRef; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
}
