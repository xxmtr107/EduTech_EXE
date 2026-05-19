package com.edutech.attendance.domain.model;

import com.edutech.attendance.domain.model.vo.GeoFencePolygon;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Getter
public class AttendanceSession {

    private UUID sessionId;
    private UUID courseId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private Set<String> allowedSsids = new HashSet<>();
    private String campusIpRange;
    private GeoFencePolygon boundary;
    private int totalEnrolled;

    protected AttendanceSession() {
    }

    public AttendanceSession(
            UUID sessionId,
            UUID courseId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            Set<String> allowedSsids,
            String campusIpRange,
            GeoFencePolygon boundary,
            int totalEnrolled
    ) {
        this.sessionId = Objects.requireNonNull(sessionId);
        this.courseId = Objects.requireNonNull(courseId);
        this.date = Objects.requireNonNull(date);
        this.startTime = Objects.requireNonNull(startTime);
        this.endTime = Objects.requireNonNull(endTime);
        this.allowedSsids = new HashSet<>(allowedSsids);
        this.campusIpRange = campusIpRange;
        this.boundary = Objects.requireNonNull(boundary);
        this.totalEnrolled = totalEnrolled;
    }

    public LocalDateTime sessionEndDateTime() {
        return LocalDateTime.of(date, endTime);
    }

    public boolean isOnDate(LocalDate checkDate) {
        return date.equals(checkDate);
    }
}
