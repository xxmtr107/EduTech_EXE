package com.edutech.user.domain.readmodel;

import com.edutech.user.domain.model.enums.StudentStatus;

import java.util.UUID;

public record StudentSummaryResult(
        UUID studentId,
        String fullName,
        String studentCode,
        String major,
        String faculty,
        double gpa,
        StudentStatus status
) {
}
