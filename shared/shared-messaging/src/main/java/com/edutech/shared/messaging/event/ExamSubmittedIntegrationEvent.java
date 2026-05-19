package com.edutech.shared.messaging.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record ExamSubmittedIntegrationEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID examSessionId,
        UUID studentId
) implements DomainEvent {

    public ExamSubmittedIntegrationEvent {
        if (eventId == null) {
            eventId = UUID.randomUUID();
        }
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }

    public static ExamSubmittedIntegrationEvent of(String aggregateId, UUID examSessionId, UUID studentId) {
        return new ExamSubmittedIntegrationEvent(
                UUID.randomUUID(),
                Instant.now(),
                aggregateId,
                1,
                examSessionId,
                studentId
        );
    }
}
