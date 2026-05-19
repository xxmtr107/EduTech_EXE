package com.edutech.exam.adapter.in.web.response;

import com.edutech.exam.domain.readmodel.StartExamResult;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StartExamResponse(
        UUID sessionId,
        UUID examTemplateId,
        UUID courseId,
        Instant scheduledEnd,
        List<QuestionView> questions,
        boolean resumed
) {

    public record QuestionView(
            UUID questionId,
            int displayOrder,
            String type,
            EncryptedContentResponse encryptedContent
    ) {
    }

    public static StartExamResponse from(StartExamResult result) {
        return new StartExamResponse(
                result.sessionId(),
                result.examTemplateId(),
                result.courseId(),
                result.scheduledEnd(),
                result.questions().stream()
                        .map(q -> new QuestionView(
                                q.questionId(),
                                q.displayOrder(),
                                q.type(),
                                EncryptedContentResponse.from(q.encryptedContent())
                        ))
                        .toList(),
                result.resumed()
        );
    }
}
