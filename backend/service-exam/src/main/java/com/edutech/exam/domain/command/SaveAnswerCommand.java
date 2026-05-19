package com.edutech.exam.domain.command;

import com.edutech.exam.domain.model.vo.EncryptedContent;

import java.util.UUID;

public record SaveAnswerCommand(
        UUID sessionId,
        UUID studentId,
        UUID questionId,
        EncryptedContent answerPayload,
        String idempotencyKey
) {
}
