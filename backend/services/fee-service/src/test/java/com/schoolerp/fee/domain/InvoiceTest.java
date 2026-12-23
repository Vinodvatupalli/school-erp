package com.schoolerp.fee.domain;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InvoiceTest {

    @Test
    void calculatesNetAmountAfterDiscount() {
        var inv = new Invoice(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "Tuition Term 1", new BigDecimal("25000.00"), new BigDecimal("2500.00"), LocalDate.now().plusDays(15));

        assertThat(inv.getNetAmount()).isEqualByComparingTo("22500.00");
        assertThat(inv.getStatus()).isEqualTo("PENDING");
    }

    @Test
    void netAmountNeverDropsBelowZero() {
        var inv = new Invoice(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "Scholarship", new BigDecimal("1000.00"), new BigDecimal("2000.00"), LocalDate.now().plusDays(15));

        assertThat(inv.getNetAmount()).isEqualByComparingTo("0.00");
    }
}
