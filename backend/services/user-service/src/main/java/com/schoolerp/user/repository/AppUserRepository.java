package com.schoolerp.user.repository;

import com.schoolerp.user.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
    List<AppUser> findBySchoolIdOrderByCreatedAtDesc(UUID schoolId);
}
