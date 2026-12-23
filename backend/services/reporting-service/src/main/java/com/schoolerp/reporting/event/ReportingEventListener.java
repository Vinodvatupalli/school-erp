package com.schoolerp.reporting.event;

import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.ProcessedEvent;
import com.schoolerp.common.events.ProcessedEventRepository;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.reporting.domain.FeeDueModel;
import com.schoolerp.reporting.repository.FeeDueModelRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class ReportingEventListener {

    private final ObjectMapper objectMapper;
    private final ProcessedEventRepository processed;
    private final FeeDueModelRepository feeDues;

    public ReportingEventListener(ObjectMapper objectMapper, ProcessedEventRepository processed, FeeDueModelRepository feeDues) {
        this.objectMapper = objectMapper;
        this.processed = processed;
        this.feeDues = feeDues;
    }

    @KafkaListener(topics = EventTopics.FEE_INVOICE_CREATED)
    @Transactional
    public void onInvoiceCreated(String rawJson) {
        JsonNode root = objectMapper.readTree(rawJson);
        UUID eventId = UUID.fromString(root.get("eventId").asText());
        if (processed.existsById(eventId)) return;
        UUID tenantId = UUID.fromString(root.get("tenantId").asText());
        UUID schoolId = UUID.fromString(root.get("schoolId").asText());
        JsonNode p = root.get("payload");
        try {
            TenantContext.set(tenantId);
            feeDues.save(new FeeDueModel(
                    UUID.fromString(p.get("invoiceId").asText()),
                    tenantId, schoolId,
                    UUID.fromString(p.get("studentId").asText()),
                    new BigDecimal(p.get("netAmount").asText())
            ));
            processed.save(new ProcessedEvent(eventId));
        } finally {
            TenantContext.clear();
        }
    }

    @KafkaListener(topics = EventTopics.FEE_PAYMENT_RECEIVED)
    @Transactional
    public void onPaymentReceived(String rawJson) {
        JsonNode root = objectMapper.readTree(rawJson);
        UUID eventId = UUID.fromString(root.get("eventId").asText());
        if (processed.existsById(eventId)) return;
        UUID tenantId = UUID.fromString(root.get("tenantId").asText());
        UUID invoiceId = UUID.fromString(root.get("payload").get("invoiceId").asText());
        try {
            TenantContext.set(tenantId);
            feeDues.findById(invoiceId).ifPresent(FeeDueModel::markPaid);
            processed.save(new ProcessedEvent(eventId));
        } finally {
            TenantContext.clear();
        }
    }
}
