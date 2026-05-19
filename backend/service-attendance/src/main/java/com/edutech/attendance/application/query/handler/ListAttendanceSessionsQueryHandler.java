package com.edutech.attendance.application.query.handler;

import com.edutech.attendance.domain.model.AttendanceSession;
import com.edutech.attendance.domain.port.in.ListAttendanceSessionsUseCase;
import com.edutech.attendance.domain.port.out.AttendanceSessionRepository;
import com.edutech.shared.domain.UseCase;
import com.edutech.shared.domain.pagination.PageRequest;
import com.edutech.shared.domain.pagination.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListAttendanceSessionsQueryHandler implements ListAttendanceSessionsUseCase {

    private final AttendanceSessionRepository sessionRepository;

    @Override
    public PageResult<AttendanceSession> list(
            UUID courseId,
            LocalDate dateFrom,
            LocalDate dateTo,
            PageRequest pageRequest
    ) {
        return sessionRepository.findByFilters(courseId, dateFrom, dateTo, pageRequest);
    }
}
