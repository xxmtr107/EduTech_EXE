package com.edutech.attendance.application.command.handler;

import com.edutech.attendance.common.exception.BusinessException;
import com.edutech.attendance.common.exception.NotFoundException;
import com.edutech.attendance.domain.command.CheckInCommand;
import com.edutech.attendance.domain.event.AbsenceThresholdBreachedEvent;
import com.edutech.attendance.domain.model.AttendanceRecord;
import com.edutech.attendance.domain.model.AttendanceSession;
import com.edutech.attendance.domain.model.enums.AttendanceStatus;
import com.edutech.attendance.domain.model.enums.ThresholdLevel;
import com.edutech.attendance.domain.model.vo.GpsCoordinate;
import com.edutech.attendance.domain.model.vo.WiFiEvidence;
import com.edutech.attendance.domain.policy.AbsenceThresholdPolicy;
import com.edutech.attendance.domain.policy.CheckInWindowPolicy;
import com.edutech.attendance.domain.policy.LateArrivalPolicy;
import com.edutech.attendance.domain.policy.WiFiValidationPolicy;
import com.edutech.attendance.domain.port.in.CheckInUseCase;
import com.edutech.attendance.domain.port.out.AttendanceCachePort;
import com.edutech.attendance.domain.port.out.AttendanceEventPublisher;
import com.edutech.attendance.domain.port.out.AttendanceRecordRepository;
import com.edutech.attendance.domain.port.out.AttendanceSessionRepository;
import com.edutech.attendance.domain.port.out.CheckInDeduplicationPort;
import com.edutech.attendance.domain.port.out.CourseSessionPort;
import com.edutech.attendance.domain.readmodel.AttendanceResult;
import com.edutech.shared.domain.UseCase;
import com.edutech.shared.messaging.event.AttendanceCheckedInIntegrationEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class CheckInCommandHandler implements CheckInUseCase {

    private final AttendanceSessionRepository sessionRepository;
    private final CourseSessionPort courseSessionPort;
    private final AttendanceRecordRepository recordRepository;
    private final CheckInDeduplicationPort deduplicationPort;
    private final AttendanceCachePort attendanceCachePort;
    private final AttendanceEventPublisher eventPublisher;

    @Override
    @Transactional
    public AttendanceResult checkIn(CheckInCommand command) {
        UUID sessionId = command.sessionId();
        UUID studentId = command.studentId();

        var cached = deduplicationPort.getCachedResult(sessionId, studentId);
        if (cached.isPresent()) {
            return new AttendanceResult(
                    cached.get().recordId(),
                    cached.get().sessionId(),
                    cached.get().studentId(),
                    cached.get().status(),
                    cached.get().checkedInAt(),
                    cached.get().message(),
                    true
            );
        }

        AttendanceSession session = resolveSession(sessionId);
        validateSessionDate(session);

        Duration dedupTtl = Duration.between(
                Instant.now(),
                session.sessionEndDateTime().plusHours(1).toInstant(ZoneOffset.UTC)
        );
        if (dedupTtl.isNegative()) {
            dedupTtl = Duration.ofHours(1);
        }

        if (!deduplicationPort.tryAcquire(sessionId, studentId, dedupTtl)) {
            return deduplicationPort.getCachedResult(sessionId, studentId)
                    .map(r -> new AttendanceResult(
                            r.recordId(), r.sessionId(), r.studentId(), r.status(),
                            r.checkedInAt(), r.message(), true))
                    .orElseThrow(() -> new BusinessException("Duplicate check-in in progress"));
        }

        WiFiEvidence evidence = new WiFiEvidence(command.ssid(), command.bssid(), command.clientIp(), Instant.now());
        GpsCoordinate gps = new GpsCoordinate(command.lat(), command.lng(), command.accuracy());

        WiFiValidationPolicy.validate(evidence, gps, session);

        Instant now = Instant.now();
        CheckInWindowPolicy.validate(now, session);
        int minutesLate = CheckInWindowPolicy.minutesAfterSessionStart(now, session);
        AttendanceStatus status = LateArrivalPolicy.determineStatus(minutesLate);

        AttendanceRecord record = AttendanceRecord.checkIn(
                UUID.randomUUID(),
                studentId,
                session.getCourseId(),
                sessionId,
                session.getDate(),
                status,
                evidence,
                gps,
                now,
                command.deviceId()
        );
        recordRepository.save(record);

        record.popEvents().forEach(eventPublisher::publish);
        eventPublisher.publish(AttendanceCheckedInIntegrationEvent.of(
                record.getRecordId().toString(),
                studentId,
                sessionId,
                status.name()
        ));

        evaluateThreshold(studentId, session.getCourseId());

        Duration cacheTtl = Duration.between(
                Instant.now(),
                session.sessionEndDateTime().plusHours(24).toInstant(ZoneOffset.UTC)
        );
        if (cacheTtl.isNegative()) {
            cacheTtl = Duration.ofHours(24);
        }
        attendanceCachePort.putSessionAttendance(sessionId, studentId, status.name(), cacheTtl);

        AttendanceResult result = new AttendanceResult(
                record.getRecordId(),
                sessionId,
                studentId,
                status,
                now,
                "Check-in successful",
                false
        );
        deduplicationPort.cacheResult(sessionId, studentId, result, dedupTtl);
        return result;
    }

    private AttendanceSession resolveSession(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .or(() -> courseSessionPort.loadSession(sessionId))
                .orElseThrow(() -> new NotFoundException("Attendance session not found"));
    }

    private void validateSessionDate(AttendanceSession session) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        if (!session.isOnDate(today)) {
            throw new BusinessException("Session is not active for today's date");
        }
    }

    private void evaluateThreshold(UUID studentId, UUID courseId) {
        var statuses = recordRepository.findStatusesByStudentAndCourse(studentId, courseId);
        double rate = AbsenceThresholdPolicy.attendanceRate(statuses);
        ThresholdLevel level = AbsenceThresholdPolicy.evaluate(rate);
        if (level != ThresholdLevel.NONE) {
            eventPublisher.publish(new AbsenceThresholdBreachedEvent(
                    UUID.randomUUID(),
                    Instant.now(),
                    studentId + ":" + courseId,
                    1,
                    studentId,
                    courseId,
                    rate,
                    level
            ));
        }
    }
}
