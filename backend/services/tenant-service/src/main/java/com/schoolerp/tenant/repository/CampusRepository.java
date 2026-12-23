package com.schoolerp.tenant.repository;

import com.schoolerp.tenant.domain.Campus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CampusRepository extends JpaRepository<Campus, UUID> {
    List<Campus> findBySchoolIdOrderByNameAsc(UUID schoolId);
}
