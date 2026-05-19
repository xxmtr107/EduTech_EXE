package com.edutech.attendance.domain.model.vo;

import java.time.Instant;

public record WiFiEvidence(
        String ssid,
        String bssid,
        String clientIp,
        Instant capturedAt
) {

    public WiFiEvidence {
        if (ssid == null || ssid.isBlank()) {
            throw new IllegalArgumentException("SSID must not be blank");
        }
        if (capturedAt == null) {
            capturedAt = Instant.now();
        }
    }
}
