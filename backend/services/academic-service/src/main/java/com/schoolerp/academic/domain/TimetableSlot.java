package com.schoolerp.academic.domain;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "timetable_slots")
public class TimetableSlot {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "section_id", nullable = false)
    private UUID sectionId;
    @Column(name = "day_of_week", nullable = false, length = 15)
    private String dayOfWeek;
    @Column(name = "period_no", nullable = false)
    private int periodNo;
    @Column(nullable = false, length = 80)
    private String subject;
    @Column(name = "teacher_id")
    private UUID teacherId;

    protected TimetableSlot() {}

    public UUID getId() { return id; }
    public UUID getSectionId() { return sectionId; }
    public String getDayOfWeek() { return dayOfWeek; }
    public int getPeriodNo() { return periodNo; }
    public String getSubject() { return subject; }
    public UUID getTeacherId() { return teacherId; }
}
