package com.schoolerp.exam.repository;

import com.schoolerp.exam.domain.Mark;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface MarkRepository extends JpaRepository<Mark, UUID> {
    List<Mark> findByExamId(UUID examId);
}
