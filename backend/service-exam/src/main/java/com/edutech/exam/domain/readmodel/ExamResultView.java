package com.edutech.exam.domain.readmodel;

import com.edutech.exam.domain.model.enums.ExamSessionState;
import com.edutech.exam.domain.model.enums.GradeLevel;
import com.edutech.exam.domain.model.vo.GradingResult;

import java.time.Instant;
import java.util.UUID;

public record ExamResultView(
        UUID sessionId,
        UUID studentId,
        UUID courseId,
        UUID examTemplateId,
        ExamSessionState state,
        GradingResult gradingResult,
        GradeLevel letterGrade,
        double totalScore,
        double maxScore,
        double percentage,
        Instant publishedAt,
        boolean published
) {
}
