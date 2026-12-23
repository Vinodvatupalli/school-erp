package com.schoolerp.tenant.service;

import com.schoolerp.common.events.EventEnvelope;
import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.Outbox;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.common.web.ResourceNotFoundException;
import com.schoolerp.tenant.domain.Campus;
import com.schoolerp.tenant.domain.School;
import com.schoolerp.tenant.domain.Tenant;
import com.schoolerp.tenant.dto.CampusResponse;
import com.schoolerp.tenant.dto.CreateCampusRequest;
import com.schoolerp.tenant.dto.CreateSchoolRequest;
import com.schoolerp.tenant.dto.SchoolResponse;
import com.schoolerp.tenant.repository.CampusRepository;
import com.schoolerp.tenant.repository.SchoolRepository;
import com.schoolerp.tenant.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TenantSchoolService {

    private final TenantRepository tenants;
    private final SchoolRepository schools;
    private final CampusRepository campuses;
    private final Outbox outbox;

    public TenantSchoolService(
            TenantRepository tenants,
            SchoolRepository schools,
            CampusRepository campuses,
            Outbox outbox) {
        this.tenants = tenants;
        this.schools = schools;
        this.campuses = campuses;
        this.outbox = outbox;
    }

    @Transactional(readOnly = true)
    public List<SchoolResponse> listSchools() {
        UUID tenantId = TenantContext.require();
        return schools.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(SchoolResponse::of)
                .toList();
    }

    @Transactional
    public SchoolResponse createSchool(CreateSchoolRequest req) {
        UUID tenantId = TenantContext.require();
        tenants.findById(tenantId).orElseGet(() ->
                tenants.save(new Tenant(tenantId, "Tenant " + tenantId.toString().substring(0, 8), tenantId.toString().substring(0, 8))));

        var school = schools.save(new School(
                UUID.randomUUID(),
                tenantId,
                req.name(),
                req.code(),
                req.board(),
                req.timezone()
        ));
        outbox.add(EventTopics.AUDIT_RECORDED, school.getId(),
                EventEnvelope.of(tenantId, school.getId(), "school.created",
                        Map.of("schoolId", school.getId(), "name", school.getName(), "code", school.getCode())));
        return SchoolResponse.of(school);
    }

    @Transactional(readOnly = true)
    public List<CampusResponse> listCampuses(UUID schoolId) {
        schools.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School not found: " + schoolId));
        return campuses.findBySchoolIdOrderByNameAsc(schoolId).stream()
                .map(CampusResponse::of)
                .toList();
    }

    @Transactional
    public CampusResponse createCampus(UUID schoolId, CreateCampusRequest req) {
        UUID tenantId = TenantContext.require();
        schools.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School not found: " + schoolId));
        var campus = campuses.save(new Campus(
                UUID.randomUUID(),
                tenantId,
                schoolId,
                req.name(),
                req.address(),
                req.city()
        ));
        outbox.add(EventTopics.AUDIT_RECORDED, campus.getId(),
                EventEnvelope.of(tenantId, schoolId, "campus.created",
                        Map.of("campusId", campus.getId(), "name", campus.getName())));
        return CampusResponse.of(campus);
    }
}
