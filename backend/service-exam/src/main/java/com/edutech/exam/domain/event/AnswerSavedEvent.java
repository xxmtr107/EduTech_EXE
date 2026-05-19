package com.edutech.exam.domain.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record AnswerSavedEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID sessionId,
        UUID questionId,
        UUID studentId,
        String idempotencyKey
) implements DomainEvent {
}
