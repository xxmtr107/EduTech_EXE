package com.edutech.shared.domain;

import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {

    UUID eventId();

    Instant occurredAt();

    String aggregateId();

    int eventVersion();

    static DomainEvent of(String aggregateId) {
        return new SimpleDomainEvent(
                UUID.randomUUID(),
                Instant.now(),
                aggregateId,
                1
        );
    }

    record SimpleDomainEvent(
            UUID eventId,
            Instant occurredAt,
            String aggregateId,
            int eventVersion
    ) implements DomainEvent {
    }
}
