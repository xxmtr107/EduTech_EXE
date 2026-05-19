package com.edutech.exam.adapter.in.web.request;

import com.edutech.exam.domain.model.vo.ExamScore;

import java.util.Map;
import java.util.UUID;

public record GradeExamRequest(
        Map<UUID, ExamScore> manualScoresByQuestion
) {
}
