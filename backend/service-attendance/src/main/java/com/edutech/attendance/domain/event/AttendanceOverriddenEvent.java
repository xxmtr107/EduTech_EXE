package com.edutech.attendance.domain.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record AttendanceOverriddenEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID recordId,
        UUID studentId,
        UUID actorId,
        String newStatus,
        String reason
) implements DomainEvent {
}
