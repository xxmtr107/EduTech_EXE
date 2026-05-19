package com.edutech.user.domain.readmodel;

import com.edutech.user.domain.model.enums.Semester;
import com.edutech.user.domain.model.enums.StudentStatus;

import java.util.UUID;

public record StudentProfileResult(
        UUID studentId,
        UUID authUserId,
        String fullName,
        String studentCode,
        String major,
        String faculty,
        Semester currentSemester,
        int semesterYear,
        double gpa,
        StudentStatus status,
        String phone,
        String avatarUrl,
        int enrollmentCount,
        double attendanceRate
) {
}
