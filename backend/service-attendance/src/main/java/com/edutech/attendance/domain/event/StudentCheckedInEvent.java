package com.edutech.attendance.domain.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record StudentCheckedInEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID studentId,
        UUID sessionId,
        UUID courseId,
        String status
) implements DomainEvent {
}
