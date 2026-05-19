package com.edutech.attendance.adapter.in.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public record CreateSessionRequest(
        @NotNull UUID courseId,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        @NotEmpty Set<@NotBlank String> allowedSsids,
        @NotBlank String campusIpRange,
        @NotEmpty List<Map<String, Double>> boundaryPolygon,
        int totalEnrolled
) {
}
