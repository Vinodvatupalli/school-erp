package com.schoolerp.student.repository;

import com.schoolerp.student.domain.Guardian;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface GuardianRepository extends JpaRepository<Guardian, UUID> {
    List<Guardian> findByStudentId(UUID studentId);
}
