package com.schoolerp.audit.controller;

import com.schoolerp.audit.domain.AuditEvent;
import com.schoolerp.audit.repository.AuditEventRepository;
import com.schoolerp.common.security.TenantContext;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/audit")
public class AuditController {

    private final AuditEventRepository repository;

    public AuditController(AuditEventRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    @Transactional(readOnly = true)
    public List<AuditEvent> listRecent() {
        return repository.findTop100ByTenantIdOrderByOccurredAtDesc(TenantContext.require());
    }
}
