package com.edutech.attendance.domain.model.vo;

import java.util.List;

/**
 * Campus geofence as a closed polygon (list of lat/lng vertices).
 */
public record GeoFencePolygon(List<GpsCoordinate> vertices) {

    public GeoFencePolygon {
        if (vertices == null || vertices.size() < 3) {
            throw new IllegalArgumentException("Geo-fence requires at least 3 vertices");
        }
        vertices = List.copyOf(vertices);
    }

    public boolean contains(GpsCoordinate point) {
        if (point == null) {
            return false;
        }
        boolean inside = false;
        int size = vertices.size();
        for (int i = 0, j = size - 1; i < size; j = i++) {
            GpsCoordinate vi = vertices.get(i);
            GpsCoordinate vj = vertices.get(j);
            boolean intersect = ((vi.lat() > point.lat()) != (vj.lat() > point.lat()))
                    && (point.lng() < (vj.lng() - vi.lng()) * (point.lat() - vi.lat()) / (vj.lat() - vi.lat()) + vi.lng());
            if (intersect) {
                inside = !inside;
            }
        }
        return inside;
    }
}
