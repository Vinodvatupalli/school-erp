package com.schoolerp.admission.repository;

import com.schoolerp.admission.domain.AdmissionApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AdmissionApplicationRepository extends JpaRepository<AdmissionApplication, UUID> {
    List<AdmissionApplication> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
