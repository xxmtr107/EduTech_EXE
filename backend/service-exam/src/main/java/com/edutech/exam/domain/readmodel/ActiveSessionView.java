package com.edutech.exam.domain.readmodel;

import com.edutech.exam.domain.model.enums.ExamSessionState;

import java.time.Instant;
import java.util.UUID;

public record ActiveSessionView(
        UUID sessionId,
        UUID examTemplateId,
        UUID courseId,
        UUID studentId,
        ExamSessionState state,
        Instant startedAt,
        Instant deadlineAt,
        int tabSwitchCount,
        boolean locked
) {
}
