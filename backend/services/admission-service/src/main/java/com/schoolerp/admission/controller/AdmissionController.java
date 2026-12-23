package com.schoolerp.admission.controller;

import com.schoolerp.admission.dto.ApplicationResponse;
import com.schoolerp.admission.dto.CreateApplicationRequest;
import com.schoolerp.admission.service.AdmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/applications")
public class AdmissionController {

    private final AdmissionService service;

    public AdmissionController(AdmissionService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','PLATFORM_ADMIN')")
    public List<ApplicationResponse> list() {
        return service.list();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','PARENT','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse submit(@Valid @RequestBody CreateApplicationRequest req) {
        return service.submit(req);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','PLATFORM_ADMIN')")
    public ApplicationResponse approve(@PathVariable UUID id) {
        return service.approve(id);
    }
}
