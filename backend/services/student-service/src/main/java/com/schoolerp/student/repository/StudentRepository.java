package com.schoolerp.student.repository;

import com.schoolerp.student.domain.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface StudentRepository extends JpaRepository<Student, UUID> {
    List<Student> findBySectionIdOrderByFirstNameAsc(UUID sectionId);
    List<Student> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
