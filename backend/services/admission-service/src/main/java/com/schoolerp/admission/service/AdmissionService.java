package com.schoolerp.admission.service;

import com.schoolerp.admission.domain.AdmissionApplication;
import com.schoolerp.admission.dto.ApplicationResponse;
import com.schoolerp.admission.dto.CreateApplicationRequest;
import com.schoolerp.admission.repository.AdmissionApplicationRepository;
import com.schoolerp.common.events.EventEnvelope;
import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.Outbox;
import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.common.web.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AdmissionService {

    private final AdmissionApplicationRepository applications;
    private final SchoolAccess access;
    private final Outbox outbox;

    public AdmissionService(AdmissionApplicationRepository applications, SchoolAccess access, Outbox outbox) {
        this.applications = applications;
        this.access = access;
        this.outbox = outbox;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> list() {
        return applications.findByTenantIdOrderByCreatedAtDesc(TenantContext.require()).stream()
                .map(ApplicationResponse::of)
                .toList();
    }

    @Transactional
    public ApplicationResponse submit(CreateApplicationRequest req) {
        access.require(req.schoolId());
        var app = applications.save(new AdmissionApplication(
                UUID.randomUUID(),
                TenantContext.require(),
                req.schoolId(),
                req.firstName(),
                req.lastName(),
                req.dateOfBirth(),
                req.grade(),
                req.guardianName()
        ));
        return ApplicationResponse.of(app);
    }

    @Transactional
    public ApplicationResponse approve(UUID id) {
        var app = applications.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
        access.require(app.getSchoolId());
        app.approve();
        outbox.add(EventTopics.ADMISSION_APPROVED, app.getId(),
                EventEnvelope.of(app.getTenantId(), app.getSchoolId(), "admission.approved", Map.of(
                        "applicationId", app.getId(),
                        "firstName", app.getFirstName(),
                        "lastName", app.getLastName() == null ? "" : app.getLastName(),
                        "dateOfBirth", app.getDateOfBirth().toString(),
                        "grade", app.getGrade()
                )));
        return ApplicationResponse.of(app);
    }
}
