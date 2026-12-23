package com.schoolerp.common.events;

import com.schoolerp.common.security.TenantContext;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
public class Outbox {

    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    public Outbox(OutboxRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public void add(String topic, UUID aggregateId, Object event) {
        UUID tenantId = TenantContext.require();
        String json = objectMapper.writeValueAsString(event);
        repository.save(new OutboxEvent(UUID.randomUUID(), tenantId, topic, aggregateId.toString(), json));
    }
}
