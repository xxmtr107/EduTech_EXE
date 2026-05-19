package com.edutech.attendance.adapter.in.web;

import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.domain.pagination.PageRequest;
import com.edutech.shared.security.SecurityContextHelper;
import com.edutech.shared.security.annotation.RequireRole;
import com.edutech.attendance.adapter.in.web.request.CheckInRequest;
import com.edutech.attendance.application.command.handler.CheckInCommandHandler;
import com.edutech.attendance.application.query.handler.GetAttendanceReportQueryHandler;
import com.edutech.attendance.application.query.handler.GetStudentAttendanceSummaryQueryHandler;
import com.edutech.attendance.common.exception.UnauthorizedException;
import com.edutech.attendance.domain.command.CheckInCommand;
import com.edutech.attendance.domain.model.AttendanceSession;
import com.edutech.attendance.domain.port.out.AttendanceSessionRepository;
import com.edutech.attendance.domain.readmodel.AttendanceDailySummary;
import com.edutech.attendance.domain.readmodel.AttendanceReportRow;
import com.edutech.attendance.domain.readmodel.AttendanceResult;
import com.edutech.attendance.domain.readmodel.StudentAttendanceSummary;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance")
public class AttendanceController {

    private final CheckInCommandHandler checkInCommandHandler;
    private final AttendanceSessionRepository sessionRepository;
    private final GetAttendanceReportQueryHandler reportQueryHandler;
    private final GetStudentAttendanceSummaryQueryHandler summaryQueryHandler;
    private final SecurityContextHelper securityContextHelper;

    @PostMapping("/check-in")
    @RequireRole({"STUDENT"})
    @Operation(summary = "Student WiFi/GPS check-in")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Checked in"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation failed")
    })
    public ApiResponse<AttendanceResult> checkIn(@Valid @RequestBody CheckInRequest request) {
        UUID studentId = securityContextHelper.getCurrentUserId()
                .orElseThrow(() -> new UnauthorizedException("Not authenticated"));
        AttendanceResult result = checkInCommandHandler.checkIn(new CheckInCommand(
                studentId,
                request.ssid(),
                request.bssid(),
                request.clientIp(),
                request.lat(),
                request.lng(),
                request.accuracy(),
                request.deviceId(),
                request.sessionId()
        ));
        return ApiResponse.ok(result);
    }

    @GetMapping("/sessions/{sessionId}")
    @RequireRole({"LECTURER", "ADMIN", "SUPER_ADMIN"})
    @Operation(summary = "Get attendance session details")
    public ApiResponse<AttendanceSession> getSession(@PathVariable UUID sessionId) {
        return ApiResponse.ok(sessionRepository.findById(sessionId)
                .orElseThrow(() -> new com.edutech.attendance.common.exception.NotFoundException("Session not found")));
    }

    @GetMapping("/courses/{courseId}/report")
    @RequireRole({"LECTURER", "ADMIN", "SUPER_ADMIN"})
    @Operation(summary = "Paginated attendance report for a course")
    public ApiResponse<List<AttendanceReportRow>> courseReport(
            @PathVariable UUID courseId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var result = reportQueryHandler.getReport(courseId, dateFrom, dateTo, PageRequest.of(page, size));
        return ApiResponse.paginated(result.content(), result, page, size);
    }

    @GetMapping("/courses/{courseId}/daily-summary")
    @RequireRole({"LECTURER", "ADMIN", "SUPER_ADMIN"})
    @Operation(summary = "Daily attendance summaries for a course")
    public ApiResponse<List<AttendanceDailySummary>> dailySummary(
            @PathVariable UUID courseId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo
    ) {
        return ApiResponse.ok(reportQueryHandler.getDailySummaries(courseId, dateFrom, dateTo));
    }

    @GetMapping("/students/{studentId}/summary")
    @Operation(summary = "Student attendance summary for a course")
    public ApiResponse<StudentAttendanceSummary> studentSummary(
            @PathVariable UUID studentId,
            @RequestParam UUID courseId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo
    ) {
        enforceStudentSelfOrPrivileged(studentId);
        return ApiResponse.ok(summaryQueryHandler.getSummary(studentId, courseId, dateFrom, dateTo));
    }

    private void enforceStudentSelfOrPrivileged(UUID studentId) {
        UUID current = securityContextHelper.getCurrentUserId()
                .orElseThrow(() -> new UnauthorizedException("Not authenticated"));
        boolean privileged = securityContextHelper.hasRole("LECTURER")
                || securityContextHelper.hasRole("ADMIN")
                || securityContextHelper.hasRole("SUPER_ADMIN");
        if (!privileged && !current.equals(studentId)) {
            throw new com.edutech.attendance.common.exception.ForbiddenException("Access denied");
        }
    }
}
