package com.edutech.attendance.domain.policy;

import com.edutech.attendance.domain.model.AttendanceSession;
import com.edutech.attendance.domain.model.vo.GeoFencePolygon;
import com.edutech.attendance.domain.model.vo.GpsCoordinate;
import com.edutech.attendance.domain.model.vo.WiFiEvidence;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WiFiValidationPolicyTest {

    private final AttendanceSession session = new AttendanceSession(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.now(),
            LocalTime.of(8, 0),
            LocalTime.of(10, 0),
            Set.of("FPTU_Campus"),
            "10.0.0.0/8",
            new GeoFencePolygon(List.of(
                    new GpsCoordinate(21.0, 105.0, 0),
                    new GpsCoordinate(21.0, 106.0, 0),
                    new GpsCoordinate(22.0, 106.0, 0),
                    new GpsCoordinate(22.0, 105.0, 0)
            )),
            30
    );

    @Test
    void validate_shouldPassWhenSsidIpAndGpsMatch() {
        WiFiEvidence evidence = new WiFiEvidence("FPTU_Campus", "aa:bb", "10.1.2.3", java.time.Instant.now());
        GpsCoordinate gps = new GpsCoordinate(21.5, 105.5, 10);
        assertThatCode(() -> WiFiValidationPolicy.validate(evidence, gps, session)).doesNotThrowAnyException();
    }

    @Test
    void validate_shouldFailWhenSsidNotAllowed() {
        WiFiEvidence evidence = new WiFiEvidence("Guest_WiFi", "aa:bb", "10.1.2.3", java.time.Instant.now());
        GpsCoordinate gps = new GpsCoordinate(21.5, 105.5, 10);
        assertThatThrownBy(() -> WiFiValidationPolicy.validate(evidence, gps, session))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SSID");
    }

    @Test
    void validate_shouldFailWhenIpOutsideCidr() {
        WiFiEvidence evidence = new WiFiEvidence("FPTU_Campus", "aa:bb", "192.168.1.1", java.time.Instant.now());
        GpsCoordinate gps = new GpsCoordinate(21.5, 105.5, 10);
        assertThatThrownBy(() -> WiFiValidationPolicy.validate(evidence, gps, session))
                .hasMessageContaining("IP");
    }

    @Test
    void validate_shouldSkipGpsWhenAccuracyAboveThreshold() {
        WiFiEvidence evidence = new WiFiEvidence("FPTU_Campus", "aa:bb", "10.1.2.3", java.time.Instant.now());
        GpsCoordinate gps = new GpsCoordinate(0, 0, 150);
        assertThatCode(() -> WiFiValidationPolicy.validate(evidence, gps, session)).doesNotThrowAnyException();
    }

    @Test
    void validate_shouldFailWhenGpsOutsidePolygon() {
        WiFiEvidence evidence = new WiFiEvidence("FPTU_Campus", "aa:bb", "10.1.2.3", java.time.Instant.now());
        GpsCoordinate gps = new GpsCoordinate(15.0, 100.0, 10);
        assertThatThrownBy(() -> WiFiValidationPolicy.validate(evidence, gps, session))
                .hasMessageContaining("geofence");
    }
}
