package com.edutech.attendance.application.command.handler;

import com.edutech.attendance.application.command.CreateAttendanceSessionCommand;
import com.edutech.attendance.domain.model.AttendanceSession;
import com.edutech.attendance.domain.port.in.CreateAttendanceSessionUseCase;
import com.edutech.attendance.domain.port.out.AttendanceSessionRepository;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class CreateAttendanceSessionCommandHandler implements CreateAttendanceSessionUseCase {

    private final AttendanceSessionRepository sessionRepository;

    @Override
    @Transactional
    public UUID create(CreateAttendanceSessionCommand command) {
        UUID sessionId = UUID.randomUUID();
        AttendanceSession session = new AttendanceSession(
                sessionId,
                command.courseId(),
                command.date(),
                command.startTime(),
                command.endTime(),
                command.allowedSsids(),
                command.campusIpRange(),
                command.boundary(),
                command.totalEnrolled()
        );
        sessionRepository.save(session);
        return sessionId;
    }
}
