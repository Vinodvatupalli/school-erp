package com.schoolerp.student.event;

import com.schoolerp.common.events.EventTopics;
import com.schoolerp.common.events.Outbox;
import com.schoolerp.common.events.ProcessedEvent;
import com.schoolerp.common.events.ProcessedEventRepository;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.student.domain.Student;
import com.schoolerp.student.dto.CreateStudentRequest;
import com.schoolerp.student.repository.StudentRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class AdmissionApprovedListener {

    private final ObjectMapper objectMapper;
    private final ProcessedEventRepository processed;
    private final StudentRepository students;
    private final Outbox outbox;

    public AdmissionApprovedListener(
            ObjectMapper objectMapper,
            ProcessedEventRepository processed,
            StudentRepository students,
            Outbox outbox) {
        this.objectMapper = objectMapper;
        this.processed = processed;
        this.students = students;
        this.outbox = outbox;
    }

    @KafkaListener(topics = EventTopics.ADMISSION_APPROVED)
    @Transactional
    public void onAdmissionApproved(String rawJson) {
        JsonNode root = objectMapper.readTree(rawJson);
        UUID eventId = UUID.fromString(root.get("eventId").asText());
        if (processed.existsById(eventId)) {
            return;
        }
        UUID tenantId = UUID.fromString(root.get("tenantId").asText());
        UUID schoolId = UUID.fromString(root.get("schoolId").asText());
        JsonNode payload = root.get("payload");

        try {
            TenantContext.set(tenantId);
            String admissionNo = "ADM-" + eventId.toString().substring(0, 8).toUpperCase();
            var req = new CreateStudentRequest(
                    schoolId,
                    null,
                    null,
                    admissionNo,
                    payload.get("firstName").asText(),
                    payload.hasNonNull("lastName") ? payload.get("lastName").asText() : null,
                    LocalDate.parse(payload.get("dateOfBirth").asText())
            );
            var student = students.save(Student.from(tenantId, req));
            outbox.add(EventTopics.STUDENT_ENROLLED, student.getId(), StudentEnrolled.of(student));
            processed.save(new ProcessedEvent(eventId));
        } finally {
            TenantContext.clear();
        }
    }
}
