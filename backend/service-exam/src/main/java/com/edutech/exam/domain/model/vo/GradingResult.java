package com.edutech.exam.domain.model.vo;

import com.edutech.exam.domain.model.enums.GradeLevel;

import java.util.Map;

public record GradingResult(
        double totalScore,
        double maxScore,
        double percentage,
        GradeLevel letterGrade,
        Map<String, Double> breakdown
) {

    public GradingResult {
        if (maxScore < 0 || totalScore < 0) {
            throw new IllegalArgumentException("Scores must be non-negative");
        }
        breakdown = Map.copyOf(breakdown);
        if (maxScore > 0) {
            percentage = (totalScore / maxScore) * 100.0;
        }
        if (letterGrade == null) {
            letterGrade = GradeLevel.fromPercentage(percentage);
        }
    }

    public static GradingResult of(double totalScore, double maxScore, Map<String, Double> breakdown) {
        double pct = maxScore == 0 ? 0.0 : (totalScore / maxScore) * 100.0;
        return new GradingResult(
                totalScore,
                maxScore,
                pct,
                GradeLevel.fromPercentage(pct),
                breakdown
        );
    }
}
