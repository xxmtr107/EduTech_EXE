package com.edutech.attendance.domain.readmodel;

import com.edutech.attendance.domain.model.enums.AttendanceStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AttendanceReportRow(
        UUID recordId,
        UUID studentId,
        UUID sessionId,
        LocalDate sessionDate,
        AttendanceStatus status,
        Instant checkedInAt,
        String overrideReason
) {
}
