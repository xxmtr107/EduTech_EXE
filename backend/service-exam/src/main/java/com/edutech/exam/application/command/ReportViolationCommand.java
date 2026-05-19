package com.edutech.exam.application.command;

import com.edutech.exam.domain.model.enums.ViolationType;

import java.util.UUID;

public record ReportViolationCommand(
        UUID sessionId,
        UUID studentId,
        ViolationType violationType
) {
}
