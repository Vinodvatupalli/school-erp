package com.schoolerp.communication.event;

import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.ProcessedEvent;
import com.schoolerp.common.events.ProcessedEventRepository;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.communication.domain.NotificationMessage;
import com.schoolerp.communication.repository.NotificationMessageRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
public class DomainNotificationListener {

    private final ObjectMapper objectMapper;
    private final ProcessedEventRepository processed;
    private final NotificationMessageRepository messages;

    public DomainNotificationListener(ObjectMapper objectMapper, ProcessedEventRepository processed, NotificationMessageRepository messages) {
        this.objectMapper = objectMapper;
        this.processed = processed;
        this.messages = messages;
    }

    @KafkaListener(topics = {
            EventTopics.STUDENT_ENROLLED,
            EventTopics.ATTENDANCE_ABSENT,
            EventTopics.FEE_INVOICE_CREATED,
            EventTopics.FEE_PAYMENT_RECEIVED,
            EventTopics.EXAM_RESULTS_PUBLISHED
    })
    @Transactional
    public void onEvent(String rawJson) {
        JsonNode root = objectMapper.readTree(rawJson);
        UUID eventId = UUID.fromString(root.get("eventId").asText());
        if (processed.existsById(eventId)) {
            return;
        }
        UUID tenantId = UUID.fromString(root.get("tenantId").asText());
        UUID schoolId = UUID.fromString(root.get("schoolId").asText());
        String eventType = root.get("eventType").asText();

        try {
            TenantContext.set(tenantId);
            messages.save(new NotificationMessage(
                    UUID.randomUUID(), tenantId, schoolId,
                    "EMAIL", "guardian@school.local",
                    "School ERP Alert: " + eventType,
                    root.get("payload").toString()
            ));
            processed.save(new ProcessedEvent(eventId));
        } finally {
            TenantContext.clear();
        }
    }
}
