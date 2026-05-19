package com.edutech.exam.domain.readmodel;

import com.edutech.exam.domain.model.vo.EncryptedContent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StartExamResult(
        UUID sessionId,
        UUID examTemplateId,
        UUID courseId,
        Instant scheduledEnd,
        List<ExamQuestionView> questions,
        boolean resumed
) {

    public record ExamQuestionView(
            UUID questionId,
            int displayOrder,
            String type,
            EncryptedContent encryptedContent
    ) {
    }
}
