package com.schoolerp.audit.event;

import com.schoolerp.audit.domain.AuditEvent;
import com.schoolerp.audit.repository.AuditEventRepository;
import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.ProcessedEvent;
import com.schoolerp.common.events.ProcessedEventRepository;
import com.schoolerp.common.security.TenantContext;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Component
public class AuditEventListener {

    private final ObjectMapper objectMapper;
    private final ProcessedEventRepository processed;
    private final AuditEventRepository repository;

    public AuditEventListener(ObjectMapper objectMapper, ProcessedEventRepository processed, AuditEventRepository repository) {
        this.objectMapper = objectMapper;
        this.processed = processed;
        this.repository = repository;
    }

    @KafkaListener(topics = EventTopics.AUDIT_RECORDED)
    @Transactional
    public void onAuditRecorded(String rawJson) {
        JsonNode root = objectMapper.readTree(rawJson);
        UUID eventId = UUID.fromString(root.get("eventId").asText());
        if (processed.existsById(eventId)) return;
        UUID tenantId = UUID.fromString(root.get("tenantId").asText());
        UUID schoolId = UUID.fromString(root.get("schoolId").asText());
        String eventType = root.get("eventType").asText();
        Instant occurredAt = Instant.parse(root.get("occurredAt").asText());
        try {
            TenantContext.set(tenantId);
            repository.save(new AuditEvent(eventId, tenantId, schoolId, eventType, root.get("payload").toString(), occurredAt));
            processed.save(new ProcessedEvent(eventId));
        } finally {
            TenantContext.clear();
        }
    }
}
