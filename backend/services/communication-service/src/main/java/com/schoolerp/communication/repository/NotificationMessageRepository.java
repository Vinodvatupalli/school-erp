package com.schoolerp.communication.repository;

import com.schoolerp.communication.domain.NotificationMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface NotificationMessageRepository extends JpaRepository<NotificationMessage, UUID> {
    List<NotificationMessage> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
}
