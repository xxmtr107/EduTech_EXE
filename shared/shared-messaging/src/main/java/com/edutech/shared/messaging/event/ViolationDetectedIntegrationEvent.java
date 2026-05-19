package com.edutech.shared.messaging.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record ViolationDetectedIntegrationEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID examSessionId,
        UUID studentId,
        String violationType,
        String severity
) implements DomainEvent {

    public ViolationDetectedIntegrationEvent {
        if (eventId == null) {
            eventId = UUID.randomUUID();
        }
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }

    public static ViolationDetectedIntegrationEvent of(
            String aggregateId,
            UUID examSessionId,
            UUID studentId,
            String violationType,
            String severity
    ) {
        return new ViolationDetectedIntegrationEvent(
                UUID.randomUUID(),
                Instant.now(),
                aggregateId,
                1,
                examSessionId,
                studentId,
                violationType,
                severity
        );
    }
}
