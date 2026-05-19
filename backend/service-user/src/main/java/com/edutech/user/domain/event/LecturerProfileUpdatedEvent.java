package com.edutech.user.domain.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record LecturerProfileUpdatedEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID authUserId
) implements DomainEvent {
}
