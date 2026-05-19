package com.edutech.exam.domain.command;

import com.edutech.exam.domain.model.enums.ViolationSeverity;
import com.edutech.exam.domain.model.enums.ViolationType;

import java.util.UUID;

public record ReportViolationCommand(
        UUID sessionId,
        UUID studentId,
        ViolationType violationType,
        ViolationSeverity severity
) {
}
