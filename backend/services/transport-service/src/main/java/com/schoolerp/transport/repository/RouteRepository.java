package com.schoolerp.transport.repository;

import com.schoolerp.transport.domain.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface RouteRepository extends JpaRepository<Route, UUID> {
    List<Route> findByTenantIdOrderByNameAsc(UUID tenantId);
}
