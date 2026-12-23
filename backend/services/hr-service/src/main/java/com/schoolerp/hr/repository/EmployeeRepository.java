package com.schoolerp.hr.repository;

import com.schoolerp.hr.domain.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    List<Employee> findByTenantIdOrderByFullNameAsc(UUID tenantId);
}
