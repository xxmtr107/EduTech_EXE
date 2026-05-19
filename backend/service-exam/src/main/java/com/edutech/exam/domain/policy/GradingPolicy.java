package com.edutech.exam.domain.policy;

import com.edutech.exam.domain.model.Answer;
import com.edutech.exam.domain.model.Question;
import com.edutech.exam.domain.model.enums.QuestionType;
import com.edutech.exam.domain.model.vo.GradingResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class GradingPolicy {

    private GradingPolicy() {
    }

    public static boolean supportsAutoGrade(QuestionType type) {
        return type == QuestionType.MCQ || type == QuestionType.FILL_BLANK;
    }

    public static double gradeAuto(Question question, Answer answer) {
        if (!supportsAutoGrade(question.getType())) {
            return 0.0;
        }
        if (answer == null || answer.getResponse() == null) {
            return 0.0;
        }
        String expected = normalize(question.getCorrectAnswer());
        String actual = normalize(answer.getResponse());
        return expected.equals(actual) ? question.getPoints() : 0.0;
    }

    public static GradingResult aggregate(List<Question> questions, List<Answer> answers) {
        Map<UUID, Answer> byQuestion = new HashMap<>();
        for (Answer answer : answers) {
            byQuestion.put(answer.getQuestionId(), answer);
        }
        Map<String, Double> breakdown = new HashMap<>();
        double total = 0.0;
        double max = 0.0;
        for (Question question : questions) {
            max += question.getPoints();
            Answer answer = byQuestion.get(question.getQuestionId());
            double earned;
            if (question.requiresManualGrading()) {
                earned = answer != null && answer.getManualScore() != null ? answer.getManualScore() : 0.0;
            } else {
                earned = gradeAuto(question, answer);
            }
            breakdown.put(question.getQuestionId().toString(), earned);
            total += earned;
        }
        return GradingResult.of(total, max, breakdown);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}
