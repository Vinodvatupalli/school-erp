package com.schoolerp.reporting.repository;

import com.schoolerp.reporting.domain.FeeDueModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface FeeDueModelRepository extends JpaRepository<FeeDueModel, UUID> {
    List<FeeDueModel> findByTenantIdAndStatusOrderByUpdatedAtDesc(UUID tenantId, String status);
}
