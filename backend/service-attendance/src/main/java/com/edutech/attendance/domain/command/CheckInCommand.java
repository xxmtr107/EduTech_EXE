package com.edutech.attendance.domain.command;

import java.util.UUID;

public record CheckInCommand(
        UUID studentId,
        String ssid,
        String bssid,
        String clientIp,
        double lat,
        double lng,
        double accuracy,
        String deviceId,
        UUID sessionId
) {
}
