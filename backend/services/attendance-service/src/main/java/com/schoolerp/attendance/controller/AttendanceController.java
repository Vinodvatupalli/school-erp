package com.schoolerp.attendance.controller;

import com.schoolerp.attendance.domain.AttendanceRecord;
import com.schoolerp.attendance.repository.AttendanceRepository;
import com.schoolerp.common.events.EventEnvelope;
import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.Outbox;
import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    public record Entry(@NotNull UUID studentId, @NotBlank String status) {}
    public record BulkMarkRequest(@NotNull UUID schoolId, @NotEmpty List<@Valid Entry> entries) {}

    private final AttendanceRepository repo;
    private final SchoolAccess access;
    private final Outbox outbox;

    public AttendanceController(AttendanceRepository repo, SchoolAccess access, Outbox outbox) {
        this.repo = repo;
        this.access = access;
        this.outbox = outbox;
    }

    @GetMapping("/sections/{id}/{date}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','TEACHER','PARENT','STUDENT','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public List<AttendanceRecord> getSectionAttendance(@PathVariable UUID id, @PathVariable LocalDate date) {
        return repo.findBySectionIdAndAttDate(id, date);
    }

    @PutMapping("/sections/{id}/{date}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER','PLATFORM_ADMIN')")
    @Transactional
    public List<AttendanceRecord> markBulk(
            @PathVariable UUID id,
            @PathVariable LocalDate date,
            @Valid @RequestBody BulkMarkRequest req) {
        access.require(req.schoolId());
        UUID tenantId = TenantContext.require();
        for (Entry entry : req.entries()) {
            var record = repo.findBySectionIdAndStudentIdAndAttDate(id, entry.studentId(), date)
                    .map(existing -> {
                        existing.setStatus(entry.status());
                        return existing;
                    })
                    .orElseGet(() -> new AttendanceRecord(UUID.randomUUID(), tenantId, req.schoolId(), id, entry.studentId(), date, entry.status()));
            repo.save(record);
            if ("ABSENT".equalsIgnoreCase(entry.status())) {
                outbox.add(EventTopics.ATTENDANCE_ABSENT, record.getId(),
                        EventEnvelope.of(tenantId, req.schoolId(), "attendance.absent",
                                Map.of("studentId", entry.studentId(), "sectionId", id, "date", date.toString())));
            }
        }
        return repo.findBySectionIdAndAttDate(id, date);
    }
}
