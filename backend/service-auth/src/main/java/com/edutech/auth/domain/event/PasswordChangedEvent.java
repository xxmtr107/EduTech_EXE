package com.edutech.auth.domain.event;

import java.time.Instant;
import java.util.UUID;

public record PasswordChangedEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        String email
) implements AuthDomainEvent {
}
