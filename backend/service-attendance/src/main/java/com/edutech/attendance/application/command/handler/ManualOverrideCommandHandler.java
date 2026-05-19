package com.edutech.attendance.application.command.handler;

import com.edutech.attendance.common.exception.NotFoundException;
import com.edutech.attendance.domain.model.enums.AttendanceStatus;
import com.edutech.attendance.domain.port.in.ManualOverrideUseCase;
import com.edutech.attendance.domain.port.out.AttendanceEventPublisher;
import com.edutech.attendance.domain.port.out.AttendanceRecordRepository;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ManualOverrideCommandHandler implements ManualOverrideUseCase {

    private final AttendanceRecordRepository recordRepository;
    private final AttendanceEventPublisher eventPublisher;

    @Override
    @Transactional
    public void overrideToExcused(UUID recordId, String reason, UUID actorId) {
        var record = recordRepository.findById(recordId)
                .orElseThrow(() -> new NotFoundException("Attendance record not found"));
        record.overrideStatus(AttendanceStatus.EXCUSED, reason, actorId);
        recordRepository.save(record);
        record.popEvents().forEach(eventPublisher::publish);
    }
}
