package com.edutech.auth.domain.event;

import java.time.Instant;
import java.util.UUID;

public record UserLockedEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        String email,
        int failedAttempts
) implements AuthDomainEvent {
}
