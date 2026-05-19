package com.edutech.attendance.domain.model;

import com.edutech.attendance.domain.event.AttendanceOverriddenEvent;
import com.edutech.attendance.domain.event.StudentCheckedInEvent;
import com.edutech.attendance.domain.model.enums.AttendanceStatus;
import com.edutech.attendance.domain.model.vo.GpsCoordinate;
import com.edutech.attendance.domain.model.vo.WiFiEvidence;
import com.edutech.shared.domain.AggregateRoot;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Getter
public class AttendanceRecord extends AggregateRoot {

    private UUID recordId;
    private UUID studentId;
    private UUID courseId;
    private UUID sessionId;
    private LocalDate sessionDate;
    private AttendanceStatus status;
    private WiFiEvidence wifiEvidence;
    private GpsCoordinate gps;
    private Instant checkedInAt;
    private String overrideReason;
    private String deviceId;

    protected AttendanceRecord() {
    }

    public static AttendanceRecord checkIn(
            UUID recordId,
            UUID studentId,
            UUID courseId,
            UUID sessionId,
            LocalDate sessionDate,
            AttendanceStatus status,
            WiFiEvidence wifiEvidence,
            GpsCoordinate gps,
            Instant checkedInAt,
            String deviceId
    ) {
        AttendanceRecord record = new AttendanceRecord();
        record.recordId = Objects.requireNonNull(recordId);
        record.studentId = Objects.requireNonNull(studentId);
        record.courseId = Objects.requireNonNull(courseId);
        record.sessionId = Objects.requireNonNull(sessionId);
        record.sessionDate = Objects.requireNonNull(sessionDate);
        record.status = Objects.requireNonNull(status);
        record.wifiEvidence = wifiEvidence;
        record.gps = gps;
        record.checkedInAt = checkedInAt != null ? checkedInAt : Instant.now();
        record.deviceId = deviceId;
        record.setId(recordId);
        record.setCreatedAt(record.checkedInAt);
        record.setUpdatedAt(record.checkedInAt);
        record.setVersion(0L);
        record.registerEvent(new StudentCheckedInEvent(
                UUID.randomUUID(),
                record.checkedInAt,
                recordId.toString(),
                1,
                studentId,
                sessionId,
                courseId,
                status.name()
        ));
        return record;
    }

    public void overrideStatus(AttendanceStatus newStatus, String reason, UUID actorId) {
        this.status = Objects.requireNonNull(newStatus);
        this.overrideReason = reason;
        registerEvent(new AttendanceOverriddenEvent(
                UUID.randomUUID(),
                Instant.now(),
                recordId.toString(),
                1,
                recordId,
                studentId,
                actorId,
                newStatus.name(),
                reason
        ));
    }
}
