package com.edutech.exam.domain.event;

import com.edutech.shared.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record ExamStartedEvent(
        UUID eventId,
        Instant occurredAt,
        String aggregateId,
        int eventVersion,
        UUID sessionId,
        UUID studentId,
        UUID examTemplateId,
        UUID courseId,
        String deviceId,
        String ssid,
        String clientIp
) implements DomainEvent {
}
