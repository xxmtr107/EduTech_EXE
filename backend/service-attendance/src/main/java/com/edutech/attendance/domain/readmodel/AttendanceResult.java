package com.edutech.attendance.domain.readmodel;

import com.edutech.attendance.domain.model.enums.AttendanceStatus;

import java.time.Instant;
import java.util.UUID;

public record AttendanceResult(
        UUID recordId,
        UUID sessionId,
        UUID studentId,
        AttendanceStatus status,
        Instant checkedInAt,
        String message,
        boolean idempotentReplay
) {
}
