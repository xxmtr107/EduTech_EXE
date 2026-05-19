package com.edutech.attendance.application.command;

import com.edutech.attendance.domain.model.vo.GeoFencePolygon;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

public record CreateAttendanceSessionCommand(
        UUID courseId,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        Set<String> allowedSsids,
        String campusIpRange,
        GeoFencePolygon boundary,
        int totalEnrolled
) {
}
