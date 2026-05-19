package com.edutech.attendance.domain.policy;

import com.edutech.attendance.domain.model.AttendanceSession;
import com.edutech.attendance.domain.model.vo.GpsCoordinate;
import com.edutech.attendance.domain.model.vo.WiFiEvidence;

public final class WiFiValidationPolicy {

    private static final double GPS_SKIP_ACCURACY_METERS = 100.0;

    private WiFiValidationPolicy() {
    }

    public static void validate(WiFiEvidence evidence, GpsCoordinate gps, AttendanceSession session) {
        if (evidence == null) {
            throw new IllegalArgumentException("WiFi evidence is required");
        }
        if (session == null) {
            throw new IllegalArgumentException("Attendance session is required");
        }
        if (!session.getAllowedSsids().contains(evidence.ssid())) {
            throw new IllegalArgumentException("SSID not allowed for this session");
        }
        if (!CidrMatcher.isIpInRange(evidence.clientIp(), session.getCampusIpRange())) {
            throw new IllegalArgumentException("Client IP is outside campus network range");
        }
        boolean skipGps = gps != null && gps.accuracyMeters() > GPS_SKIP_ACCURACY_METERS;
        if (!skipGps) {
            if (gps == null) {
                throw new IllegalArgumentException("GPS coordinates are required");
            }
            if (!session.getBoundary().contains(gps)) {
                throw new IllegalArgumentException("GPS location is outside campus geofence");
            }
        }
    }
}
