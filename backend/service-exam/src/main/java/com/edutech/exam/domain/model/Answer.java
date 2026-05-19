package com.edutech.exam.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Answer {

    private final UUID answerId;
    private final UUID sessionId;
    private final UUID questionId;
    private final UUID studentId;
    private String response;
    private Double manualScore;
    private Instant savedAt;
    private String idempotencyKey;

    public Answer(UUID answerId, UUID sessionId, UUID questionId, UUID studentId) {
        this.answerId = Objects.requireNonNull(answerId);
        this.sessionId = Objects.requireNonNull(sessionId);
        this.questionId = Objects.requireNonNull(questionId);
        this.studentId = Objects.requireNonNull(studentId);
    }

    public UUID getAnswerId() {
        return answerId;
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public UUID getQuestionId() {
        return questionId;
    }

    public UUID getStudentId() {
        return studentId;
    }

    public String getResponse() {
        return response;
    }

    public Double getManualScore() {
        return manualScore;
    }

    public Instant getSavedAt() {
        return savedAt;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void save(String response, String idempotencyKey, Instant savedAt) {
        this.response = response;
        this.idempotencyKey = idempotencyKey;
        this.savedAt = savedAt;
    }

    public void gradeManually(double score) {
        this.manualScore = score;
    }
}
