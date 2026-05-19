package com.edutech.shared.messaging.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record MaterialUploadedIntegrationEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID courseId,
        UUID lessonId,
        String materialType,
        String s3Key
) implements DomainEvent {

    public MaterialUploadedIntegrationEvent {
        if (eventId == null) {
            eventId = UUID.randomUUID();
        }
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }

    public static MaterialUploadedIntegrationEvent of(
            String aggregateId,
            UUID courseId,
            UUID lessonId,
            String materialType,
            String s3Key
    ) {
        return new MaterialUploadedIntegrationEvent(
                UUID.randomUUID(),
                Instant.now(),
                aggregateId,
                1,
                courseId,
                lessonId,
                materialType,
                s3Key
        );
    }
}
