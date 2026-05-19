package com.edutech.auth.domain.event;

import java.time.Instant;
import java.util.UUID;

public record UserRegisteredEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        String email,
        String role
) implements AuthDomainEvent {

    public UserRegisteredEvent {
        if (eventId == null) {
            eventId = UUID.randomUUID();
        }
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }
}
