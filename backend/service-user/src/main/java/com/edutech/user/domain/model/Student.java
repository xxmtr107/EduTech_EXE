package com.edutech.user.domain.model;

import com.edutech.user.domain.event.StudentProfileUpdatedEvent;
import com.edutech.user.domain.model.enums.Semester;
import com.edutech.user.domain.model.enums.StudentStatus;
import com.edutech.user.domain.model.vo.Gpa;
import com.edutech.user.domain.model.vo.StudentCode;
import com.edutech.user.domain.model.vo.StudentId;
import com.edutech.user.domain.model.vo.UserId;
import com.edutech.user.domain.policy.ProfileUpdatePolicy;
import com.edutech.shared.domain.AggregateRoot;
import lombok.Getter;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Getter
public class Student extends AggregateRoot {

    private StudentId studentId;
    private UserId authUserId;
    private String fullName;
    private StudentCode studentCode;
    private String major;
    private String faculty;
    private Semester currentSemester;
    private int semesterYear;
    private Gpa gpa;
    private StudentStatus status;
    private String phone;
    private String avatarUrl;
    private int enrollmentCount;
    private int attendancePresent;
    private int attendanceTotal;
    private final Map<String, Double> subjectScores = new HashMap<>();

    protected Student() {
    }

    public Student(
            StudentId studentId,
            UserId authUserId,
            String fullName,
            StudentCode studentCode,
            String major,
            String faculty,
            Semester currentSemester,
            int semesterYear
    ) {
        this.studentId = Objects.requireNonNull(studentId);
        this.authUserId = Objects.requireNonNull(authUserId);
        this.fullName = Objects.requireNonNull(fullName);
        this.studentCode = Objects.requireNonNull(studentCode);
        this.major = major;
        this.faculty = faculty;
        this.currentSemester = currentSemester;
        this.semesterYear = semesterYear;
        this.gpa = Gpa.zero();
        this.status = StudentStatus.ACTIVE;
        setId(studentId.value());
        setCreatedAt(Instant.now());
        setUpdatedAt(Instant.now());
        setVersion(0L);
    }

    public void updateProfile(String phone, String avatarUrl) {
        ProfileUpdatePolicy.validateStudentUpdate(phone, avatarUrl);
        this.phone = phone;
        this.avatarUrl = avatarUrl;
        registerEvent(new StudentProfileUpdatedEvent(
                UUID.randomUUID(),
                Instant.now(),
                studentId.value().toString(),
                1,
                authUserId.value()
        ));
    }

    public void recordGrade(String subject, double score) {
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("Subject must not be blank");
        }
        if (score < 0 || score > 10) {
            throw new IllegalArgumentException("Score must be between 0 and 10");
        }
        double onFourPointScale = score / 10.0 * 4.0;
        subjectScores.put(subject.trim(), onFourPointScale);
        this.gpa = Gpa.of(recalculateGpa());
    }

    private double recalculateGpa() {
        if (subjectScores.isEmpty()) {
            return 0.0;
        }
        return subjectScores.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    public void updateDenormalizedStats(int enrollmentCount, int attendancePresent, int attendanceTotal) {
        this.enrollmentCount = enrollmentCount;
        this.attendancePresent = attendancePresent;
        this.attendanceTotal = attendanceTotal;
    }

    public double attendanceRate() {
        if (attendanceTotal == 0) {
            return 0.0;
        }
        return (double) attendancePresent / attendanceTotal;
    }
}
