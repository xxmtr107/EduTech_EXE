package com.edutech.attendance.application.query.handler;

import com.edutech.attendance.domain.model.AttendanceRecord;
import com.edutech.attendance.domain.model.enums.AttendanceStatus;
import com.edutech.attendance.domain.policy.AbsenceThresholdPolicy;
import com.edutech.attendance.domain.port.in.GetStudentAttendanceSummaryUseCase;
import com.edutech.attendance.domain.port.out.AttendanceRecordRepository;
import com.edutech.attendance.domain.readmodel.AttendanceDailySummary;
import com.edutech.attendance.domain.readmodel.StudentAttendanceSummary;
import com.edutech.shared.domain.UseCase;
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
public class GetStudentAttendanceSummaryQueryHandler implements GetStudentAttendanceSummaryUseCase {

    private final AttendanceRecordRepository recordRepository;

    @Override
    public StudentAttendanceSummary getSummary(UUID studentId, UUID courseId, LocalDate dateFrom, LocalDate dateTo) {
        List<AttendanceRecord> records = recordRepository.findByStudentAndCourse(studentId, courseId, dateFrom, dateTo);
        List<AttendanceStatus> statuses = records.stream().map(AttendanceRecord::getStatus).toList();
        double rate = AbsenceThresholdPolicy.attendanceRate(statuses);
        var level = AbsenceThresholdPolicy.evaluate(rate);

        Map<LocalDate, List<AttendanceRecord>> byDate = records.stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getSessionDate));
        List<AttendanceDailySummary> daily = new ArrayList<>();
        for (var entry : byDate.entrySet()) {
            int present = (int) entry.getValue().stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count();
            int late = (int) entry.getValue().stream().filter(r -> r.getStatus() == AttendanceStatus.LATE).count();
            int absent = (int) entry.getValue().stream().filter(r -> r.getStatus() == AttendanceStatus.ABSENT).count();
            int total = entry.getValue().size();
            double dayRate = total == 0 ? 0.0 : ((present + late) * 100.0 / total);
            daily.add(new AttendanceDailySummary(entry.getKey(), present, absent, late, total, dayRate));
        }

        return new StudentAttendanceSummary(
                studentId,
                courseId,
                rate * 100.0,
                level,
                daily
        );
    }
}
