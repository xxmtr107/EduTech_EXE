package com.edutech.exam.domain.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record TabSwitchDetectedEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID sessionId,
        UUID studentId,
        int tabSwitchCount
) implements DomainEvent {
}
