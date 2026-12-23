package com.schoolerp.attendance.repository;

import com.schoolerp.attendance.domain.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceRepository extends JpaRepository<AttendanceRecord, UUID> {
    List<AttendanceRecord> findBySectionIdAndAttDate(UUID sectionId, LocalDate attDate);
    Optional<AttendanceRecord> findBySectionIdAndStudentIdAndAttDate(UUID sectionId, UUID studentId, LocalDate attDate);
}
