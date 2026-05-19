package com.edutech.course.adapter.in.web;

import com.edutech.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/courses/sessions")
@Tag(name = "Course Sessions")
public class CourseSessionLookupController {

    @GetMapping("/{sessionId}")
    @Operation(summary = "Get course session config for attendance (inter-service)")
    public ApiResponse<CourseSessionResponse> getSession(@PathVariable UUID sessionId) {
        return ApiResponse.ok(CourseSessionResponse.sample(sessionId));
    }

    public record CourseSessionResponse(
            UUID sessionId,
            UUID courseId,
            String date,
            String startTime,
            String endTime,
            List<String> allowedSsids,
            String campusIpRange,
            List<Map<String, Double>> boundaryPolygon,
            int totalEnrolled
    ) {
        static CourseSessionResponse sample(UUID sessionId) {
            return new CourseSessionResponse(
                    sessionId,
                    UUID.fromString("00000000-0000-0000-0000-000000000101"),
                    java.time.LocalDate.now().toString(),
                    "08:00",
                    "10:00",
                    List.of("FPTU_Campus", "FPTU_WiFi"),
                    "10.0.0.0/8",
                    List.of(
                            Map.of("lat", 21.0, "lng", 105.0),
                            Map.of("lat", 21.0, "lng", 106.0),
                            Map.of("lat", 22.0, "lng", 106.0),
                            Map.of("lat", 22.0, "lng", 105.0)
                    ),
                    40
            );
        }
    }
}
