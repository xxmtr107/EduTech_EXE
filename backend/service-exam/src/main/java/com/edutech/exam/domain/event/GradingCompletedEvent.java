package com.edutech.exam.domain.event;

import com.edutech.exam.domain.model.vo.GradingResult;
import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record GradingCompletedEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID sessionId,
        UUID studentId,
        UUID courseId,
        GradingResult gradingResult
) implements DomainEvent {
}
