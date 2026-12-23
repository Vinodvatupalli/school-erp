package com.schoolerp.fee.controller;

import com.schoolerp.common.events.EventEnvelope;
import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.Outbox;
import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.common.web.ResourceNotFoundException;
import com.schoolerp.fee.domain.Invoice;
import com.schoolerp.fee.domain.Payment;
import com.schoolerp.fee.repository.InvoiceRepository;
import com.schoolerp.fee.repository.PaymentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class FeeController {

    public record CreateInvoiceRequest(@NotNull UUID schoolId, @NotNull UUID studentId, @NotBlank String title,
                                       @NotNull @Positive BigDecimal amount, BigDecimal discount, @NotNull LocalDate dueDate) {}
    public record CreatePaymentOrderRequest(@NotNull UUID invoiceId, @NotBlank String provider) {}

    private final InvoiceRepository invoices;
    private final PaymentRepository payments;
    private final SchoolAccess access;
    private final Outbox outbox;

    public FeeController(InvoiceRepository invoices, PaymentRepository payments, SchoolAccess access, Outbox outbox) {
        this.invoices = invoices;
        this.payments = payments;
        this.access = access;
        this.outbox = outbox;
    }

    @GetMapping("/invoices")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','ACCOUNTANT','PARENT','STUDENT','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public List<Invoice> listInvoices() {
        return invoices.findByTenantIdOrderByCreatedAtDesc(TenantContext.require());
    }

    @PostMapping("/invoices")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','ACCOUNTANT','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Invoice createInvoice(@Valid @RequestBody CreateInvoiceRequest req) {
        access.require(req.schoolId());
        UUID tenantId = TenantContext.require();
        var inv = invoices.save(new Invoice(UUID.randomUUID(), tenantId, req.schoolId(), req.studentId(),
                req.title(), req.amount(), req.discount(), req.dueDate()));
        outbox.add(EventTopics.FEE_INVOICE_CREATED, inv.getId(),
                EventEnvelope.of(tenantId, req.schoolId(), "fee.invoice-created",
                        Map.of("invoiceId", inv.getId(), "studentId", inv.getStudentId(), "netAmount", inv.getNetAmount())));
        return inv;
    }

    @PostMapping("/payments/orders")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','ACCOUNTANT','PARENT','STUDENT','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Payment createPaymentOrder(@Valid @RequestBody CreatePaymentOrderRequest req) {
        var inv = invoices.findById(req.invoiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + req.invoiceId()));
        access.require(inv.getSchoolId());
        String ref = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        var payment = payments.save(new Payment(UUID.randomUUID(), inv.getTenantId(), inv.getSchoolId(),
                inv.getId(), req.provider(), ref, inv.getNetAmount(), "CASH".equalsIgnoreCase(req.provider()) ? "CAPTURED" : "CREATED"));
        if ("CASH".equalsIgnoreCase(req.provider())) {
            inv.markPaid();
            outbox.add(EventTopics.FEE_PAYMENT_RECEIVED, payment.getId(),
                    EventEnvelope.of(inv.getTenantId(), inv.getSchoolId(), "fee.payment-received",
                            Map.of("paymentId", payment.getId(), "invoiceId", inv.getId(), "amount", payment.getAmount())));
        }
        return payment;
    }
}
