package com.schoolerp.exam.domain;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class MarkTest {
    @Test
    void computesGradesCorrectly() {
        assertThat(Mark.computeGrade(new BigDecimal("95"), 100)).isEqualTo("A+");
        assertThat(Mark.computeGrade(new BigDecimal("82"), 100)).isEqualTo("A");
        assertThat(Mark.computeGrade(new BigDecimal("71"), 100)).isEqualTo("B");
        assertThat(Mark.computeGrade(new BigDecimal("35"), 100)).isEqualTo("F");
    }
}
