package com.edutech.exam.domain.model;

import com.edutech.exam.domain.model.enums.DifficultyLevel;
import com.edutech.exam.domain.model.enums.QuestionType;
import com.edutech.exam.domain.model.vo.EncryptedContent;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Question {

    private final UUID questionId;
    private final QuestionType type;
    private final DifficultyLevel difficulty;
    private final String stem;
    private final List<String> options;
    private final String correctAnswer;
    private final double points;
    private EncryptedContent encryptedStem;
    private EncryptedContent encryptedOptions;

    public Question(
            UUID questionId,
            QuestionType type,
            DifficultyLevel difficulty,
            String stem,
            List<String> options,
            String correctAnswer,
            double points
    ) {
        this.questionId = Objects.requireNonNull(questionId);
        this.type = Objects.requireNonNull(type);
        this.difficulty = Objects.requireNonNull(difficulty);
        this.stem = Objects.requireNonNull(stem);
        this.options = List.copyOf(options);
        this.correctAnswer = correctAnswer;
        this.points = points;
    }

    public UUID getQuestionId() {
        return questionId;
    }

    public QuestionType getType() {
        return type;
    }

    public DifficultyLevel getDifficulty() {
        return difficulty;
    }

    public String getStem() {
        return stem;
    }

    public List<String> getOptions() {
        return options;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public double getPoints() {
        return points;
    }

    public EncryptedContent getEncryptedStem() {
        return encryptedStem;
    }

    public EncryptedContent getEncryptedOptions() {
        return encryptedOptions;
    }

    public void applyEncryption(EncryptedContent stem, EncryptedContent options) {
        this.encryptedStem = stem;
        this.encryptedOptions = options;
    }

    public boolean requiresManualGrading() {
        return type == QuestionType.ESSAY;
    }
}
