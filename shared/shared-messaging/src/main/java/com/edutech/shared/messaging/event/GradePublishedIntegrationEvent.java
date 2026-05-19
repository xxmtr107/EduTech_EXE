package com.edutech.shared.messaging.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record GradePublishedIntegrationEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID studentId,
        UUID assignmentId,
        double score
) implements DomainEvent {

    public GradePublishedIntegrationEvent {
        if (eventId == null) {
            eventId = UUID.randomUUID();
        }
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }

    public static GradePublishedIntegrationEvent of(String aggregateId, UUID studentId, UUID assignmentId, double score) {
        return new GradePublishedIntegrationEvent(
                UUID.randomUUID(),
                Instant.now(),
                aggregateId,
                1,
                studentId,
                assignmentId,
                score
        );
    }
}
