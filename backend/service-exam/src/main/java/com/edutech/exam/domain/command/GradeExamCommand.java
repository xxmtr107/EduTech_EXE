package com.edutech.exam.domain.command;

import com.edutech.exam.domain.model.vo.ExamScore;

import java.util.Map;
import java.util.UUID;

public record GradeExamCommand(
        UUID sessionId,
        UUID graderId,
        Map<UUID, ExamScore> manualScoresByQuestion
) {
}
