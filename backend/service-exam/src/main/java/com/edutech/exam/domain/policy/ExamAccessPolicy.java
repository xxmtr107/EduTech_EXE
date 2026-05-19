package com.edutech.exam.domain.policy;

import com.edutech.exam.domain.model.ExamTemplate;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class ExamAccessPolicy {

    private ExamAccessPolicy() {
    }

    public static void validateAccess(ExamTemplate template, UUID studentId, Instant now) {
        Objects.requireNonNull(template);
        Objects.requireNonNull(studentId);
        if (!template.isPublished()) {
            throw new IllegalStateException("Exam template is not published");
        }
        if (now.isBefore(template.getScheduledStart())) {
            throw new IllegalStateException("Exam has not started yet");
        }
        if (now.isAfter(template.getScheduledEnd())) {
            throw new IllegalStateException("Exam window has ended");
        }
    }
}
