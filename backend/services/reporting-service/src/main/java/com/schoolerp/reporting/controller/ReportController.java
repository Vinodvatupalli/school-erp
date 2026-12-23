package com.schoolerp.reporting.controller;

import com.schoolerp.common.security.TenantContext;
import com.schoolerp.reporting.domain.FeeDueModel;
import com.schoolerp.reporting.repository.FeeDueModelRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final FeeDueModelRepository feeDues;

    public ReportController(FeeDueModelRepository feeDues) {
        this.feeDues = feeDues;
    }

    @GetMapping("/fee-dues")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','ACCOUNTANT','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public List<FeeDueModel> feeDues() {
        return feeDues.findByTenantIdAndStatusOrderByUpdatedAtDesc(TenantContext.require(), "PENDING");
    }
}
