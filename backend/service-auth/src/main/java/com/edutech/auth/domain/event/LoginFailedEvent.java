package com.edutech.auth.domain.event;

import java.time.Instant;
import java.util.UUID;

public record LoginFailedEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        String email,
        String reason,
        String ipAddress
) implements AuthDomainEvent {
}
