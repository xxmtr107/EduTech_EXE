package com.edutech.user.domain;

import com.edutech.user.domain.model.Student;
import com.edutech.user.domain.model.enums.Semester;
import com.edutech.user.domain.model.vo.Gpa;
import com.edutech.user.domain.model.vo.StudentCode;
import com.edutech.user.domain.model.vo.StudentId;
import com.edutech.user.domain.model.vo.UserId;
import com.edutech.user.domain.policy.ProfileUpdatePolicy;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StudentDomainTest {

    @Test
    void gpa_shouldStayWithinValidRange() {
        assertThatThrownBy(() -> Gpa.of(4.1)).isInstanceOf(IllegalArgumentException.class);
        assertThat(Gpa.of(3.5).value()).isEqualTo(3.5);
    }

    @Test
    void recordGrade_shouldUpdateGpaAsAverage() {
        Student student = sampleStudent();
        student.recordGrade("PRJ301", 8.0);
        student.recordGrade("DBI202", 9.0);
        assertThat(student.getGpa().value()).isBetween(3.0, 3.8);
    }

    @Test
    void profileUpdatePolicy_shouldRejectLongPhone() {
        assertThatThrownBy(() -> ProfileUpdatePolicy.validateStudentUpdate("x".repeat(21), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateProfile_shouldAllowPhoneAndAvatarOnly() {
        Student student = sampleStudent();
        student.updateProfile("0901234567", "https://cdn.example/avatar.png");
        assertThat(student.getPhone()).isEqualTo("0901234567");
        assertThat(student.getAvatarUrl()).isEqualTo("https://cdn.example/avatar.png");
        assertThat(student.popEvents()).hasSize(1);
    }

    private Student sampleStudent() {
        return new Student(
                StudentId.generate(),
                UserId.of(UUID.randomUUID()),
                "Nguyen Van A",
                StudentCode.of("SE123456"),
                "Software Engineering",
                "Computing",
                Semester.SPRING,
                2026
        );
    }
}
