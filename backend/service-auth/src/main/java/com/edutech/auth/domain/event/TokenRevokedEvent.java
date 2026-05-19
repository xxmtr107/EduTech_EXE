package com.edutech.auth.domain.event;

import java.time.Instant;
import java.util.UUID;

public record TokenRevokedEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID userId,
        String tokenType
) implements AuthDomainEvent {
}
