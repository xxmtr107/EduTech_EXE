package com.edutech.auth.domain.event;

import java.time.Instant;
import java.util.UUID;

public record LoginSucceededEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        String email,
        String deviceId,
        String ipAddress
) implements AuthDomainEvent {
}
