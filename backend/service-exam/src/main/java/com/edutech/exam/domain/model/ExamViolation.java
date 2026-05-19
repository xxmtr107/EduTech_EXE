package com.edutech.exam.domain.model;

import com.edutech.exam.domain.model.enums.ViolationSeverity;
import com.edutech.exam.domain.model.enums.ViolationType;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ExamViolation(
        UUID violationId,
        ViolationType type,
        ViolationSeverity severity,
        Instant detectedAt
) {

    public ExamViolation {
        violationId = Objects.requireNonNull(violationId, "violationId must not be null");
        type = Objects.requireNonNull(type, "type must not be null");
        severity = Objects.requireNonNull(severity, "severity must not be null");
        detectedAt = detectedAt != null ? detectedAt : Instant.now();
    }

    public static ExamViolation of(ViolationType type, ViolationSeverity severity) {
        return new ExamViolation(UUID.randomUUID(), type, severity, Instant.now());
    }
}
