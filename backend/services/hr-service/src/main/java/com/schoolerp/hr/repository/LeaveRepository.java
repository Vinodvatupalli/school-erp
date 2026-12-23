package com.schoolerp.hr.repository;

import com.schoolerp.hr.domain.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface LeaveRepository extends JpaRepository<LeaveRequest, UUID> {
}
