package com.edutech.exam.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class ExamTemplate {

    private final UUID templateId;
    private final UUID courseId;
    private final UUID questionBankId;
    private final String title;
    private final int durationMinutes;
    private final int questionCount;
    private final Instant scheduledStart;
    private final Instant scheduledEnd;
    private final boolean published;

    public ExamTemplate(
            UUID templateId,
            UUID courseId,
            UUID questionBankId,
            String title,
            int durationMinutes,
            int questionCount,
            Instant scheduledStart,
            Instant scheduledEnd,
            boolean published
    ) {
        this.templateId = Objects.requireNonNull(templateId);
        this.courseId = Objects.requireNonNull(courseId);
        this.questionBankId = Objects.requireNonNull(questionBankId);
        this.title = Objects.requireNonNull(title);
        this.durationMinutes = durationMinutes;
        this.questionCount = questionCount;
        this.scheduledStart = Objects.requireNonNull(scheduledStart);
        this.scheduledEnd = Objects.requireNonNull(scheduledEnd);
        this.published = published;
    }

    public UUID getTemplateId() {
        return templateId;
    }

    public UUID getCourseId() {
        return courseId;
    }

    public UUID getQuestionBankId() {
        return questionBankId;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public Instant getScheduledStart() {
        return scheduledStart;
    }

    public Instant getScheduledEnd() {
        return scheduledEnd;
    }

    public boolean isPublished() {
        return published;
    }
}
