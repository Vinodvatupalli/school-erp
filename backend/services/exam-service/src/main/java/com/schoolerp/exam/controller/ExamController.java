package com.schoolerp.exam.controller;

import com.schoolerp.common.events.EventEnvelope;
import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.Outbox;
import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.common.web.ResourceNotFoundException;
import com.schoolerp.exam.domain.Exam;
import com.schoolerp.exam.domain.Mark;
import com.schoolerp.exam.repository.ExamRepository;
import com.schoolerp.exam.repository.MarkRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/exams")
public class ExamController {

    public record CreateExamRequest(@NotNull UUID schoolId, @NotBlank String name, @Positive int maxMarks) {}
    public record EnterMarkRequest(@NotNull UUID studentId, @NotBlank String subject, @NotNull BigDecimal score) {}

    private final ExamRepository exams;
    private final MarkRepository marks;
    private final SchoolAccess access;
    private final Outbox outbox;

    public ExamController(ExamRepository exams, MarkRepository marks, SchoolAccess access, Outbox outbox) {
        this.exams = exams;
        this.marks = marks;
        this.access = access;
        this.outbox = outbox;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','TEACHER','STUDENT','PARENT','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public List<Exam> list() {
        return exams.findByTenantIdOrderByCreatedAtDesc(TenantContext.require());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Exam create(@Valid @RequestBody CreateExamRequest req) {
        access.require(req.schoolId());
        return exams.save(new Exam(UUID.randomUUID(), TenantContext.require(), req.schoolId(), req.name(), req.maxMarks()));
    }

    @PutMapping("/{id}/marks")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER','PLATFORM_ADMIN')")
    @Transactional
    public Mark enterMark(@PathVariable UUID id, @Valid @RequestBody EnterMarkRequest req) {
        var exam = exams.findById(id).orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + id));
        access.require(exam.getSchoolId());
        return marks.save(new Mark(UUID.randomUUID(), exam.getTenantId(), exam.getSchoolId(),
                id, req.studentId(), req.subject(), req.score(), exam.getMaxMarks()));
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','PLATFORM_ADMIN')")
    @Transactional
    public Exam publish(@PathVariable UUID id) {
        var exam = exams.findById(id).orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + id));
        access.require(exam.getSchoolId());
        exam.publish();
        outbox.add(EventTopics.EXAM_RESULTS_PUBLISHED, exam.getId(),
                EventEnvelope.of(exam.getTenantId(), exam.getSchoolId(), "exam.results-published",
                        Map.of("examId", exam.getId(), "name", exam.getName())));
        return exam;
    }
}
