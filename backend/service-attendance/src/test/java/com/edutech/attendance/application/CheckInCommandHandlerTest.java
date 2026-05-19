package com.edutech.attendance.application;

import com.edutech.attendance.application.command.handler.CheckInCommandHandler;
import com.edutech.attendance.domain.command.CheckInCommand;
import com.edutech.attendance.domain.model.AttendanceRecord;
import com.edutech.attendance.domain.model.AttendanceSession;
import com.edutech.attendance.domain.model.enums.AttendanceStatus;
import com.edutech.attendance.domain.model.vo.GeoFencePolygon;
import com.edutech.attendance.domain.model.vo.GpsCoordinate;
import com.edutech.attendance.domain.port.out.AttendanceCachePort;
import com.edutech.attendance.domain.port.out.AttendanceEventPublisher;
import com.edutech.attendance.domain.port.out.AttendanceRecordRepository;
import com.edutech.attendance.domain.port.out.AttendanceSessionRepository;
import com.edutech.attendance.domain.port.out.CheckInDeduplicationPort;
import com.edutech.attendance.domain.port.out.CourseSessionPort;
import com.edutech.attendance.domain.readmodel.AttendanceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckInCommandHandlerTest {

    @Mock
    private AttendanceSessionRepository sessionRepository;
    @Mock
    private CourseSessionPort courseSessionPort;
    @Mock
    private AttendanceRecordRepository recordRepository;
    @Mock
    private CheckInDeduplicationPort deduplicationPort;
    @Mock
    private AttendanceCachePort attendanceCachePort;
    @Mock
    private AttendanceEventPublisher eventPublisher;

    @InjectMocks
    private CheckInCommandHandler handler;

    private UUID sessionId;
    private UUID studentId;
    private AttendanceSession session;

    @BeforeEach
    void setUp() {
        sessionId = UUID.randomUUID();
        studentId = UUID.randomUUID();
        session = new AttendanceSession(
                sessionId,
                UUID.randomUUID(),
                LocalDate.now(java.time.ZoneOffset.UTC),
                LocalTime.now(java.time.ZoneOffset.UTC).minusMinutes(5),
                LocalTime.now(java.time.ZoneOffset.UTC).plusHours(2),
                Set.of("FPTU_Campus"),
                "10.0.0.0/8",
                new GeoFencePolygon(java.util.List.of(
                        new GpsCoordinate(21.0, 105.0, 0),
                        new GpsCoordinate(21.0, 106.0, 0),
                        new GpsCoordinate(22.0, 106.0, 0),
                        new GpsCoordinate(22.0, 105.0, 0)
                )),
                30
        );
    }

    @Test
    void checkIn_shouldReturnCachedResultOnDuplicate() {
        AttendanceResult cached = new AttendanceResult(
                UUID.randomUUID(), sessionId, studentId, AttendanceStatus.PRESENT,
                java.time.Instant.now(), "Already checked in", true
        );
        when(deduplicationPort.getCachedResult(sessionId, studentId)).thenReturn(Optional.of(cached));

        AttendanceResult result = handler.checkIn(sampleCommand());

        assertThat(result.idempotentReplay()).isTrue();
        verify(recordRepository, times(0)).save(any());
    }

    @Test
    void checkIn_shouldFailWhenSsidNotAllowed() {
        when(deduplicationPort.getCachedResult(sessionId, studentId)).thenReturn(Optional.empty());
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(deduplicationPort.tryAcquire(eq(sessionId), eq(studentId), any(Duration.class))).thenReturn(true);

        CheckInCommand command = new CheckInCommand(
                studentId, "Guest", "bb", "10.0.0.1", 21.5, 105.5, 10, "dev", sessionId
        );

        assertThatThrownBy(() -> handler.checkIn(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("SSID");
    }

    @Test
    void checkIn_shouldMarkLateWhenArrivingAfter15Minutes() {
        session = new AttendanceSession(
                sessionId,
                UUID.randomUUID(),
                LocalDate.now(java.time.ZoneOffset.UTC),
                LocalTime.now(java.time.ZoneOffset.UTC).minusMinutes(20),
                LocalTime.now(java.time.ZoneOffset.UTC).plusHours(2),
                Set.of("FPTU_Campus"),
                "10.0.0.0/8",
                session.getBoundary(),
                30
        );
        when(deduplicationPort.getCachedResult(sessionId, studentId)).thenReturn(Optional.empty());
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(deduplicationPort.tryAcquire(eq(sessionId), eq(studentId), any(Duration.class))).thenReturn(true);
        when(recordRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(recordRepository.findStatusesByStudentAndCourse(any(), any())).thenReturn(java.util.List.of());

        AttendanceResult result = handler.checkIn(sampleCommand());

        assertThat(result.status()).isEqualTo(AttendanceStatus.LATE);
    }

    private CheckInCommand sampleCommand() {
        return new CheckInCommand(
                studentId, "FPTU_Campus", "bb", "10.0.0.1", 21.5, 105.5, 10, "dev", sessionId
        );
    }
}
