package com.edutech.attendance.domain.port.in;

import com.edutech.attendance.domain.readmodel.AttendanceDailySummary;
import com.edutech.attendance.domain.readmodel.AttendanceReportRow;
import com.edutech.shared.domain.pagination.PageRequest;
import com.edutech.shared.domain.pagination.PageResult;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface GetAttendanceReportUseCase {

    PageResult<AttendanceReportRow> getReport(UUID courseId, LocalDate dateFrom, LocalDate dateTo, PageRequest pageRequest);

    List<AttendanceDailySummary> getDailySummaries(UUID courseId, LocalDate dateFrom, LocalDate dateTo);
}
