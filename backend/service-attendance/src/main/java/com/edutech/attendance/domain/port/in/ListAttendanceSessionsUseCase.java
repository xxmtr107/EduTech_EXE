package com.edutech.attendance.domain.port.in;

import com.edutech.attendance.domain.model.AttendanceSession;
import com.edutech.shared.domain.pagination.PageRequest;
import com.edutech.shared.domain.pagination.PageResult;

import java.time.LocalDate;
import java.util.UUID;

public interface ListAttendanceSessionsUseCase {

    PageResult<AttendanceSession> list(UUID courseId, LocalDate dateFrom, LocalDate dateTo, PageRequest pageRequest);
}
