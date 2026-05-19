package com.edutech.user.domain.readmodel;

import com.edutech.user.domain.model.enums.AcademicRank;

import java.util.Set;
import java.util.UUID;

public record LecturerProfileResult(
        UUID lecturerId,
        UUID authUserId,
        String fullName,
        String staffCode,
        String department,
        AcademicRank rank,
        Set<String> teachingSubjects,
        String bio,
        String officeHours
) {
}
