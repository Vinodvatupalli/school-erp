package com.schoolerp.tenant.service;

import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.Outbox;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.tenant.domain.School;
import com.schoolerp.tenant.domain.Tenant;
import com.schoolerp.tenant.dto.CreateSchoolRequest;
import com.schoolerp.tenant.repository.CampusRepository;
import com.schoolerp.tenant.repository.SchoolRepository;
import com.schoolerp.tenant.repository.TenantRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantSchoolServiceTest {

    @Mock TenantRepository tenants;
    @Mock SchoolRepository schools;
    @Mock CampusRepository campuses;
    @Mock Outbox outbox;

    private TenantSchoolService service;
    private final UUID tenantId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        TenantContext.set(tenantId);
        service = new TenantSchoolService(tenants, schools, campuses, outbox);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void createSchoolPersistsAndPublishesAuditEvent() {
        when(tenants.findById(tenantId)).thenReturn(Optional.of(new Tenant(tenantId, "Demo Org", "demo")));
        when(schools.save(any(School.class))).thenAnswer(inv -> inv.getArgument(0));

        var res = service.createSchool(new CreateSchoolRequest("Greenwood High", "GWH-01", "CBSE", "Asia/Kolkata"));

        assertThat(res.tenantId()).isEqualTo(tenantId);
        assertThat(res.name()).isEqualTo("Greenwood High");
        assertThat(res.code()).isEqualTo("GWH-01");
        verify(outbox).add(eq(EventTopics.AUDIT_RECORDED), eq(res.id()), any());
    }
}
