package com.edutech.attendance.domain.policy;

import com.edutech.attendance.domain.model.enums.AttendanceStatus;

public final class LateArrivalPolicy {

    private static final int LATE_THRESHOLD_MINUTES = 15;
    private static final int ABSENT_THRESHOLD_MINUTES = 30;

    private LateArrivalPolicy() {
    }

    public static AttendanceStatus determineStatus(int minutesAfterStart) {
        if (minutesAfterStart > ABSENT_THRESHOLD_MINUTES) {
            return AttendanceStatus.ABSENT;
        }
        if (minutesAfterStart > LATE_THRESHOLD_MINUTES) {
            return AttendanceStatus.LATE;
        }
        return AttendanceStatus.PRESENT;
    }
}
