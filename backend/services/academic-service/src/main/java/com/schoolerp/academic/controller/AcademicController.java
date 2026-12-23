package com.schoolerp.academic.controller;

import com.schoolerp.academic.domain.SchoolClass;
import com.schoolerp.academic.domain.TimetableSlot;
import com.schoolerp.academic.repository.SchoolClassRepository;
import com.schoolerp.academic.repository.TimetableSlotRepository;
import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class AcademicController {

    public record CreateClassRequest(@NotNull UUID schoolId, @NotBlank String academicYear, @NotBlank String name) {}

    private final SchoolClassRepository classes;
    private final TimetableSlotRepository timetable;
    private final SchoolAccess access;

    public AcademicController(SchoolClassRepository classes, TimetableSlotRepository timetable, SchoolAccess access) {
        this.classes = classes;
        this.timetable = timetable;
        this.access = access;
    }

    @GetMapping("/classes")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','TEACHER','STUDENT','PARENT','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public List<SchoolClass> listClasses() {
        return classes.findByTenantIdOrderByNameAsc(TenantContext.require());
    }

    @PostMapping("/classes")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public SchoolClass createClass(@Valid @RequestBody CreateClassRequest req) {
        access.require(req.schoolId());
        return classes.save(new SchoolClass(UUID.randomUUID(), TenantContext.require(), req.schoolId(), req.academicYear(), req.name()));
    }

    @GetMapping("/sections/{id}/timetable")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','TEACHER','STUDENT','PARENT','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public List<TimetableSlot> getTimetable(@PathVariable UUID id) {
        return timetable.findBySectionIdOrderByDayOfWeekAscPeriodNoAsc(id);
    }
}
