package com.edutech.exam.application.command;

import com.edutech.exam.domain.model.enums.DifficultyLevel;
import com.edutech.exam.domain.model.enums.QuestionType;

import java.util.List;
import java.util.UUID;

public record CreateQuestionCommand(
        UUID questionBankId,
        QuestionType type,
        DifficultyLevel difficulty,
        String stem,
        List<String> options,
        String correctAnswer,
        double points
) {
}
