package com.edutech.attendance.application.query.handler;

import com.edutech.attendance.domain.model.AttendanceRecord;
import com.edutech.attendance.domain.model.enums.AttendanceStatus;
import com.edutech.attendance.domain.port.in.GetAttendanceReportUseCase;
import com.edutech.attendance.domain.port.out.AttendanceRecordRepository;
import com.edutech.attendance.domain.readmodel.AttendanceDailySummary;
import com.edutech.attendance.domain.readmodel.AttendanceReportRow;
import com.edutech.shared.domain.UseCase;
import com.edutech.shared.domain.pagination.PageRequest;
import com.edutech.shared.domain.pagination.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@UseCase
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetAttendanceReportQueryHandler implements GetAttendanceReportUseCase {

    private final AttendanceRecordRepository recordRepository;

    @Override
    public PageResult<AttendanceReportRow> getReport(
            UUID courseId,
            LocalDate dateFrom,
            LocalDate dateTo,
            PageRequest pageRequest
    ) {
        PageResult<AttendanceRecord> page = recordRepository.findByCourseAndDateRange(
                courseId, dateFrom, dateTo, pageRequest
        );
        return PageResult.of(
                page.content().stream().map(this::toRow).toList(),
                page.totalElements(),
                page.totalPages(),
                page.hasNext()
        );
    }

    @Override
    public List<AttendanceDailySummary> getDailySummaries(UUID courseId, LocalDate dateFrom, LocalDate dateTo) {
        PageResult<AttendanceRecord> all = recordRepository.findByCourseAndDateRange(
                courseId, dateFrom, dateTo, PageRequest.of(0, 10_000)
        );
        Map<LocalDate, List<AttendanceRecord>> byDate = all.content().stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getSessionDate));
        List<AttendanceDailySummary> summaries = new ArrayList<>();
        for (var entry : byDate.entrySet()) {
            int present = (int) entry.getValue().stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count();
            int late = (int) entry.getValue().stream().filter(r -> r.getStatus() == AttendanceStatus.LATE).count();
            int absent = (int) entry.getValue().stream().filter(r -> r.getStatus() == AttendanceStatus.ABSENT).count();
            int total = entry.getValue().size();
            double rate = total == 0 ? 0.0 : ((present + late) * 100.0 / total);
            summaries.add(new AttendanceDailySummary(entry.getKey(), present, absent, late, total, rate));
        }
        return summaries;
    }

    private AttendanceReportRow toRow(AttendanceRecord record) {
        return new AttendanceReportRow(
                record.getRecordId(),
                record.getStudentId(),
                record.getSessionId(),
                record.getSessionDate(),
                record.getStatus(),
                record.getCheckedInAt(),
                record.getOverrideReason()
        );
    }
}
