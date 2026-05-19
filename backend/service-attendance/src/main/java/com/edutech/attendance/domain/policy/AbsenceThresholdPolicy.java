package com.edutech.attendance.domain.policy;

import com.edutech.attendance.domain.model.enums.AttendanceStatus;
import com.edutech.attendance.domain.model.enums.ThresholdLevel;

import java.util.Collection;

public final class AbsenceThresholdPolicy {

    private static final double WARN_THRESHOLD = 0.80;
    private static final double ALERT_THRESHOLD = 0.75;
    private static final double CRITICAL_THRESHOLD = 0.70;

    private AbsenceThresholdPolicy() {
    }

    public static double attendanceRate(Collection<AttendanceStatus> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return 1.0;
        }
        long attended = statuses.stream()
                .filter(s -> s == AttendanceStatus.PRESENT || s == AttendanceStatus.LATE || s == AttendanceStatus.EXCUSED)
                .count();
        return (double) attended / statuses.size();
    }

    public static ThresholdLevel evaluate(double attendanceRate) {
        if (attendanceRate < CRITICAL_THRESHOLD) {
            return ThresholdLevel.CRITICAL;
        }
        if (attendanceRate < ALERT_THRESHOLD) {
            return ThresholdLevel.ALERT;
        }
        if (attendanceRate < WARN_THRESHOLD) {
            return ThresholdLevel.WARN;
        }
        return ThresholdLevel.NONE;
    }
}
