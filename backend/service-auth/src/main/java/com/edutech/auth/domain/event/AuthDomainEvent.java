package com.edutech.auth.domain.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public interface AuthDomainEvent extends DomainEvent {

    record BaseAuthEvent(
            UUID eventId,
            Instant occurredAt,
            String aggregateId,
            int eventVersion
    ) implements AuthDomainEvent {
    }

    static AuthDomainEvent base(String aggregateId) {
        return new BaseAuthEvent(UUID.randomUUID(), Instant.now(), aggregateId, 1);
    }
}
