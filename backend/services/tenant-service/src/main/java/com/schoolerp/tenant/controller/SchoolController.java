package com.schoolerp.tenant.controller;

import com.schoolerp.tenant.dto.CampusResponse;
import com.schoolerp.tenant.dto.CreateCampusRequest;
import com.schoolerp.tenant.dto.CreateSchoolRequest;
import com.schoolerp.tenant.dto.SchoolResponse;
import com.schoolerp.tenant.service.TenantSchoolService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/schools")
public class SchoolController {

    private final TenantSchoolService service;

    public SchoolController(TenantSchoolService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER','ACCOUNTANT')")
    public List<SchoolResponse> listSchools() {
        return service.listSchools();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','SCHOOL_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolResponse createSchool(@Valid @RequestBody CreateSchoolRequest req) {
        return service.createSchool(req);
    }

    @GetMapping("/{id}/campuses")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','SCHOOL_ADMIN','PRINCIPAL','TEACHER')")
    public List<CampusResponse> listCampuses(@PathVariable UUID id) {
        return service.listCampuses(id);
    }

    @PostMapping("/{id}/campuses")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','SCHOOL_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public CampusResponse createCampus(@PathVariable UUID id, @Valid @RequestBody CreateCampusRequest req) {
        return service.createCampus(id, req);
    }
}
