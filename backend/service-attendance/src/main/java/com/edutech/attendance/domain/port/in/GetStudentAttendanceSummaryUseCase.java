package com.edutech.attendance.domain.port.in;

import com.edutech.attendance.domain.readmodel.StudentAttendanceSummary;

import java.time.LocalDate;
import java.util.UUID;

public interface GetStudentAttendanceSummaryUseCase {

    StudentAttendanceSummary getSummary(UUID studentId, UUID courseId, LocalDate dateFrom, LocalDate dateTo);
}
