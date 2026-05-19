package com.edutech.attendance.adapter.in.web;

import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.domain.pagination.PageRequest;
import com.edutech.shared.security.SecurityContextHelper;
import com.edutech.shared.security.annotation.RequireRole;
import com.edutech.attendance.adapter.in.web.request.CreateSessionRequest;
import com.edutech.attendance.adapter.in.web.request.OverrideAttendanceRequest;
import com.edutech.attendance.application.command.CreateAttendanceSessionCommand;
import com.edutech.attendance.application.command.handler.CreateAttendanceSessionCommandHandler;
import com.edutech.attendance.application.command.handler.ManualOverrideCommandHandler;
import com.edutech.attendance.application.query.handler.ListAttendanceSessionsQueryHandler;
import com.edutech.attendance.common.exception.UnauthorizedException;
import com.edutech.attendance.domain.model.AttendanceSession;
import com.edutech.attendance.domain.model.vo.GeoFencePolygon;
import com.edutech.attendance.domain.model.vo.GpsCoordinate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance Admin")
public class AttendanceAdminController {

    private final ManualOverrideCommandHandler manualOverrideCommandHandler;
    private final CreateAttendanceSessionCommandHandler createSessionCommandHandler;
    private final ListAttendanceSessionsQueryHandler listSessionsQueryHandler;
    private final SecurityContextHelper securityContextHelper;

    @PutMapping("/{recordId}/override")
    @RequireRole({"LECTURER", "ADMIN", "SUPER_ADMIN"})
    @Operation(summary = "Manually override attendance to EXCUSED")
    public ApiResponse<Void> override(
            @PathVariable UUID recordId,
            @Valid @RequestBody OverrideAttendanceRequest request
    ) {
        UUID actorId = securityContextHelper.getCurrentUserId()
                .orElseThrow(() -> new UnauthorizedException("Not authenticated"));
        manualOverrideCommandHandler.overrideToExcused(recordId, request.reason(), actorId);
        return ApiResponse.ok(null);
    }

    @PostMapping("/sessions")
    @RequireRole({"ADMIN", "SUPER_ADMIN"})
    @Operation(summary = "Create attendance session")
    public ApiResponse<UUID> createSession(@Valid @RequestBody CreateSessionRequest request) {
        List<GpsCoordinate> vertices = request.boundaryPolygon().stream()
                .map(m -> new GpsCoordinate(m.get("lat"), m.get("lng"), 0))
                .toList();
        UUID sessionId = createSessionCommandHandler.create(new CreateAttendanceSessionCommand(
                request.courseId(),
                request.date(),
                request.startTime(),
                request.endTime(),
                request.allowedSsids(),
                request.campusIpRange(),
                new GeoFencePolygon(vertices),
                request.totalEnrolled()
        ));
        return ApiResponse.ok(sessionId);
    }

    @GetMapping("/sessions")
    @RequireRole({"ADMIN", "SUPER_ADMIN"})
    @Operation(summary = "List attendance sessions with filters")
    public ApiResponse<List<AttendanceSession>> listSessions(
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var result = listSessionsQueryHandler.list(courseId, dateFrom, dateTo, PageRequest.of(page, size));
        return ApiResponse.paginated(result.content(), result, page, size);
    }
}
