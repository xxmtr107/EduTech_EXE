package com.edutech.exam.domain.readmodel;

import java.time.Instant;
import java.util.UUID;

public record SaveAnswerResult(
        UUID answerId,
        UUID sessionId,
        UUID questionId,
        Instant savedAt,
        boolean duplicate
) {
}
