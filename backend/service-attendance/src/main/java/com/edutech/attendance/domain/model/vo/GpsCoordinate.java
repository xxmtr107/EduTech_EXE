package com.edutech.attendance.domain.model.vo;

public record GpsCoordinate(double lat, double lng, double accuracyMeters) {

    public GpsCoordinate {
        if (lat < -90 || lat > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (lng < -180 || lng > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
        if (accuracyMeters < 0) {
            throw new IllegalArgumentException("Accuracy must be >= 0");
        }
    }
}
