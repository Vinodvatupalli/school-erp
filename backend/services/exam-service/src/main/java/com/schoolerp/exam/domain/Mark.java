package com.schoolerp.exam.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "marks")
public class Mark {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "exam_id", nullable = false)
    private UUID examId;
    @Column(name = "student_id", nullable = false)
    private UUID studentId;
    @Column(nullable = false, length = 80)
    private String subject;
    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal score;
    @Column(nullable = false, length = 5)
    private String grade;

    protected Mark() {}

    public Mark(UUID id, UUID tenantId, UUID schoolId, UUID examId, UUID studentId, String subject, BigDecimal score, int maxMarks) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.examId = examId;
        this.studentId = studentId;
        this.subject = subject;
        this.score = score;
        this.grade = computeGrade(score, maxMarks);
    }

    public static String computeGrade(BigDecimal score, int maxMarks) {
        double pct = maxMarks <= 0 ? 0 : (score.doubleValue() / maxMarks) * 100.0;
        if (pct >= 90) return "A+";
        if (pct >= 80) return "A";
        if (pct >= 70) return "B";
        if (pct >= 60) return "C";
        if (pct >= 40) return "D";
        return "F";
    }

    public UUID getId() { return id; }
    public UUID getExamId() { return examId; }
    public UUID getStudentId() { return studentId; }
    public String getSubject() { return subject; }
    public BigDecimal getScore() { return score; }
    public String getGrade() { return grade; }
}
