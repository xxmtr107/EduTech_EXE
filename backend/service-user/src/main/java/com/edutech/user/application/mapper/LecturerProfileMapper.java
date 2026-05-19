package com.edutech.user.application.mapper;

import com.edutech.user.domain.model.Lecturer;
import com.edutech.user.domain.readmodel.LecturerProfileResult;

import java.util.Set;

public final class LecturerProfileMapper {

    private LecturerProfileMapper() {
    }

    public static LecturerProfileResult toProfile(Lecturer lecturer) {
        return new LecturerProfileResult(
                lecturer.getLecturerId().value(),
                lecturer.getAuthUserId().value(),
                lecturer.getFullName(),
                lecturer.getStaffCode(),
                lecturer.getDepartment(),
                lecturer.getRank(),
                Set.copyOf(lecturer.getTeachingSubjects()),
                lecturer.getBio(),
                lecturer.getOfficeHours()
        );
    }
}
