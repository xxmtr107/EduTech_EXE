package com.edutech.shared.messaging.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record AttendanceCheckedInIntegrationEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID studentId,
        UUID sessionId,
        String status
) implements DomainEvent {

    public AttendanceCheckedInIntegrationEvent {
        if (eventId == null) {
            eventId = UUID.randomUUID();
        }
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }

    public static AttendanceCheckedInIntegrationEvent of(
            String aggregateId,
            UUID studentId,
            UUID sessionId,
            String status
    ) {
        return new AttendanceCheckedInIntegrationEvent(
                UUID.randomUUID(),
                Instant.now(),
                aggregateId,
                1,
                studentId,
                sessionId,
                status
        );
    }
}
