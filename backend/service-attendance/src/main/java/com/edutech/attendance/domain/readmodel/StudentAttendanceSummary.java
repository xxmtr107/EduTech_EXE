package com.edutech.attendance.domain.readmodel;

import com.edutech.attendance.domain.model.enums.ThresholdLevel;

import java.util.List;
import java.util.UUID;

public record StudentAttendanceSummary(
        UUID studentId,
        UUID courseId,
        double overallAttendanceRatePercent,
        ThresholdLevel thresholdLevel,
        List<AttendanceDailySummary> dailySummaries
) {
}
