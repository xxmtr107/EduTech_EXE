package com.edutech.exam.domain.model.vo;

public record ExamScore(double earned, double max) {

    public ExamScore {
        if (max < 0 || earned < 0) {
            throw new IllegalArgumentException("Scores must be non-negative");
        }
        if (earned > max && max > 0) {
            throw new IllegalArgumentException("Earned score cannot exceed max score");
        }
    }

    public double percentage() {
        if (max == 0) {
            return 0.0;
        }
        return (earned / max) * 100.0;
    }
}
