package com.schoolerp.common.events;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
        UUID eventId,
        UUID tenantId,
        UUID schoolId,
        Instant occurredAt,
        int version,
        String eventType,
        T payload
) {
    public static <T> EventEnvelope<T> of(UUID tenantId, UUID schoolId, String eventType, T payload) {
        return new EventEnvelope<>(
                UUID.randomUUID(),
                tenantId,
                schoolId,
                Instant.now(),
                1,
                eventType,
                payload
        );
    }
}
