package com.schoolerp.academic.repository;

import com.schoolerp.academic.domain.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, UUID> {
    List<SchoolClass> findByTenantIdOrderByNameAsc(UUID tenantId);
}
