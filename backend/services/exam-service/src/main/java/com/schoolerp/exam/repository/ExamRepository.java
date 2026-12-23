package com.schoolerp.exam.repository;

import com.schoolerp.exam.domain.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ExamRepository extends JpaRepository<Exam, UUID> {
    List<Exam> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
