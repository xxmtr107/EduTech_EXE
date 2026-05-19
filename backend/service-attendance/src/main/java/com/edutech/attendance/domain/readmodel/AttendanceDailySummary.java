package com.edutech.attendance.domain.readmodel;

import java.time.LocalDate;

public record AttendanceDailySummary(
        LocalDate date,
        int presentCount,
        int absentCount,
        int lateCount,
        int totalEnrolled,
        double attendanceRatePercent
) {
}
