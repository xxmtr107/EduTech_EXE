package com.edutech.attendance.adapter.in.web;

import com.edutech.shared.security.JwtVerifier;
import com.edutech.shared.security.SecurityContextHelper;
import com.edutech.attendance.adapter.in.web.filter.JwtAuthFilter;
import com.edutech.attendance.application.command.handler.CheckInCommandHandler;
import com.edutech.attendance.application.command.handler.CreateAttendanceSessionCommandHandler;
import com.edutech.attendance.application.command.handler.ManualOverrideCommandHandler;
import com.edutech.attendance.application.query.handler.ListAttendanceSessionsQueryHandler;
import com.edutech.attendance.application.query.handler.GetAttendanceReportQueryHandler;
import com.edutech.attendance.application.query.handler.GetStudentAttendanceSummaryQueryHandler;
import com.edutech.attendance.common.exception.ForbiddenException;
import com.edutech.attendance.common.exception.GlobalExceptionHandler;
import com.edutech.attendance.config.SecurityConfig;
import com.edutech.attendance.domain.model.enums.AttendanceStatus;
import com.edutech.attendance.domain.port.out.AttendanceSessionRepository;
import com.edutech.attendance.domain.readmodel.AttendanceResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.security.PublicKey;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = {AttendanceController.class, AttendanceAdminController.class},
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtAuthFilter.class}
        )
)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CheckInCommandHandler checkInCommandHandler;
    @MockBean
    private ManualOverrideCommandHandler manualOverrideCommandHandler;
    @MockBean
    private CreateAttendanceSessionCommandHandler createAttendanceSessionCommandHandler;
    @MockBean
    private ListAttendanceSessionsQueryHandler listAttendanceSessionsQueryHandler;
    @MockBean
    private GetAttendanceReportQueryHandler reportQueryHandler;
    @MockBean
    private GetStudentAttendanceSummaryQueryHandler summaryQueryHandler;
    @MockBean
    private AttendanceSessionRepository sessionRepository;
    @MockBean
    private SecurityContextHelper securityContextHelper;
    @MockBean
    private JwtVerifier jwtVerifier;
    @MockBean
    private PublicKey jwtPublicKey;

    private final UUID studentId = UUID.randomUUID();
    private final UUID sessionId = UUID.randomUUID();

    @Test
    void checkIn_shouldReturn200() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.of(studentId));
        when(checkInCommandHandler.checkIn(any())).thenReturn(new AttendanceResult(
                UUID.randomUUID(), sessionId, studentId, AttendanceStatus.PRESENT,
                Instant.now(), "OK", false
        ));

        mockMvc.perform(post("/api/v1/attendance/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sessionId":"%s",
                                  "ssid":"FPTU_Campus",
                                  "bssid":"aa:bb",
                                  "clientIp":"10.0.0.5",
                                  "lat":21.5,
                                  "lng":105.5,
                                  "accuracy":10,
                                  "deviceId":"phone-1"
                                }
                                """.formatted(sessionId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void checkIn_shouldReturn400WhenWifiInvalid() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.of(studentId));
        when(checkInCommandHandler.checkIn(any()))
                .thenThrow(new IllegalArgumentException("SSID not allowed for this session"));

        mockMvc.perform(post("/api/v1/attendance/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sessionId":"%s",
                                  "ssid":"Guest",
                                  "bssid":"aa:bb",
                                  "clientIp":"10.0.0.5",
                                  "lat":21.5,
                                  "lng":105.5,
                                  "accuracy":10,
                                  "deviceId":"phone-1"
                                }
                                """.formatted(sessionId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void override_shouldReturn403WhenForbidden() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.of(studentId));
        doThrow(new ForbiddenException("Only lecturers can override attendance"))
                .when(manualOverrideCommandHandler)
                .overrideToExcused(any(), any(), any());

        mockMvc.perform(put("/api/v1/attendance/{id}/override", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Medical leave\"}"))
                .andExpect(status().isForbidden());
    }
}
