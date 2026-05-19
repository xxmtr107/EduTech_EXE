package com.edutech.user.application.mapper;

import com.edutech.user.domain.model.Student;
import com.edutech.user.domain.readmodel.StudentProfileResult;
import com.edutech.user.domain.readmodel.StudentSummaryResult;

public final class StudentProfileMapper {

    private StudentProfileMapper() {
    }

    public static StudentProfileResult toProfile(Student student) {
        return new StudentProfileResult(
                student.getStudentId().value(),
                student.getAuthUserId().value(),
                student.getFullName(),
                student.getStudentCode().value(),
                student.getMajor(),
                student.getFaculty(),
                student.getCurrentSemester(),
                student.getSemesterYear(),
                student.getGpa().value(),
                student.getStatus(),
                student.getPhone(),
                student.getAvatarUrl(),
                student.getEnrollmentCount(),
                student.attendanceRate()
        );
    }

    public static StudentSummaryResult toSummary(Student student) {
        return new StudentSummaryResult(
                student.getStudentId().value(),
                student.getFullName(),
                student.getStudentCode().value(),
                student.getMajor(),
                student.getFaculty(),
                student.getGpa().value(),
                student.getStatus()
        );
    }
}
