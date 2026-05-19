package com.edutech.attendance.domain.policy;

import com.edutech.attendance.domain.model.AttendanceSession;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class CheckInWindowPolicy {

    private static final int EARLY_MINUTES = 15;
    private static final int LATE_WINDOW_MINUTES = 30;

    private CheckInWindowPolicy() {
    }

    public static void validate(Instant checkInAt, AttendanceSession session) {
        LocalDateTime sessionStart = LocalDateTime.of(session.getDate(), session.getStartTime());
        LocalDateTime windowStart = sessionStart.minusMinutes(EARLY_MINUTES);
        LocalDateTime windowEnd = sessionStart.plusMinutes(LATE_WINDOW_MINUTES);
        LocalDateTime checkIn = LocalDateTime.ofInstant(checkInAt, ZoneOffset.UTC);
        if (checkIn.isBefore(windowStart) || checkIn.isAfter(windowEnd)) {
            throw new IllegalArgumentException("Check-in is outside the allowed time window");
        }
    }

    public static int minutesAfterSessionStart(Instant checkInAt, AttendanceSession session) {
        LocalDateTime sessionStart = LocalDateTime.of(session.getDate(), session.getStartTime());
        LocalDateTime checkIn = LocalDateTime.ofInstant(checkInAt, ZoneOffset.UTC);
        return (int) java.time.Duration.between(sessionStart, checkIn).toMinutes();
    }
}
