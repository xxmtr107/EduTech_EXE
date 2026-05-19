package com.edutech.shared.messaging;

import java.time.Instant;
import java.util.UUID;

public record MessageEnvelope<T>(
        UUID eventId,
        String eventType,
        T payload,
        String traceId,
        int version,
        Instant timestamp
) {

    public static <T> MessageEnvelope<T> of(String eventType, T payload, String traceId) {
        return new MessageEnvelope<>(
                UUID.randomUUID(),
                eventType,
                payload,
                traceId,
                1,
                Instant.now()
        );
    }
}
