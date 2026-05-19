package com.edutech.attendance.adapter.in.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CheckInRequest(
        @NotNull UUID sessionId,
        @NotBlank String ssid,
        String bssid,
        @NotBlank String clientIp,
        double lat,
        double lng,
        double accuracy,
        @NotBlank String deviceId
) {
}
