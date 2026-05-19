package com.edutech.exam.application.command;

import java.util.UUID;

public record SaveAnswerCommand(
        UUID sessionId,
        UUID studentId,
        UUID questionId,
        String response,
        String idempotencyKey
) {
}
