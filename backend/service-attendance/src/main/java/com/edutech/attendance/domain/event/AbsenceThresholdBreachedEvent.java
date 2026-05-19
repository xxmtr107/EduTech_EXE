package com.edutech.attendance.domain.event;

import com.edutech.attendance.domain.model.enums.ThresholdLevel;
import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record AbsenceThresholdBreachedEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID studentId,
        UUID courseId,
        double attendanceRate,
        ThresholdLevel level
) implements DomainEvent {
}
