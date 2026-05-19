package com.edutech.user.domain.model;

import com.edutech.user.domain.event.LecturerProfileUpdatedEvent;
import com.edutech.user.domain.model.enums.AcademicRank;
import com.edutech.user.domain.model.vo.LecturerId;
import com.edutech.user.domain.model.vo.UserId;
import com.edutech.user.domain.policy.ProfileUpdatePolicy;
import com.edutech.shared.domain.AggregateRoot;
import lombok.Getter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Getter
public class Lecturer extends AggregateRoot {

    private LecturerId lecturerId;
    private UserId authUserId;
    private String fullName;
    private String staffCode;
    private String department;
    private AcademicRank rank;
    private Set<String> teachingSubjects = new HashSet<>();
    private String bio;
    private String officeHours;

    protected Lecturer() {
    }

    public Lecturer(
            LecturerId lecturerId,
            UserId authUserId,
            String fullName,
            String staffCode,
            String department,
            AcademicRank rank
    ) {
        this.lecturerId = Objects.requireNonNull(lecturerId);
        this.authUserId = Objects.requireNonNull(authUserId);
        this.fullName = Objects.requireNonNull(fullName);
        this.staffCode = Objects.requireNonNull(staffCode);
        this.department = department;
        this.rank = rank != null ? rank : AcademicRank.INSTRUCTOR;
        setId(lecturerId.value());
        setCreatedAt(Instant.now());
        setUpdatedAt(Instant.now());
        setVersion(0L);
    }

    public void updateProfile(String bio, String officeHours) {
        ProfileUpdatePolicy.validateLecturerUpdate(bio, officeHours);
        this.bio = bio;
        this.officeHours = officeHours;
        registerEvent(new LecturerProfileUpdatedEvent(
                UUID.randomUUID(),
                Instant.now(),
                lecturerId.value().toString(),
                1,
                authUserId.value()
        ));
    }

    public void addTeachingSubject(String subject) {
        if (subject != null && !subject.isBlank()) {
            teachingSubjects.add(subject.trim());
        }
    }

    public void removeTeachingSubject(String subject) {
        teachingSubjects.remove(subject);
    }
}
