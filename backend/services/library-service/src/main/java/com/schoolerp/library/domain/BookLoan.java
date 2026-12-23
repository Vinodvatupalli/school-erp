package com.schoolerp.library.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Entity
@Table(name = "loans")
public class BookLoan {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "book_id", nullable = false)
    private UUID bookId;
    @Column(name = "borrower_id", nullable = false)
    private UUID borrowerId;
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    @Column(name = "returned_at")
    private Instant returnedAt;
    @Column(name = "fine_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal fineAmount = BigDecimal.ZERO;

    protected BookLoan() {}

    public BookLoan(UUID id, UUID tenantId, UUID schoolId, UUID bookId, UUID borrowerId, LocalDate dueDate) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.bookId = bookId;
        this.borrowerId = borrowerId;
        this.dueDate = dueDate;
    }

    public UUID getId() { return id; }
    public UUID getSchoolId() { return schoolId; }
    public UUID getBookId() { return bookId; }
    public UUID getBorrowerId() { return borrowerId; }
    public LocalDate getDueDate() { return dueDate; }
    public Instant getReturnedAt() { return returnedAt; }
    public BigDecimal getFineAmount() { return fineAmount; }

    public void markReturned(LocalDate today) {
        this.returnedAt = Instant.now();
        long overdueDays = ChronoUnit.DAYS.between(dueDate, today);
        if (overdueDays > 0) {
            this.fineAmount = BigDecimal.valueOf(overdueDays * 5L);
        }
    }
}
