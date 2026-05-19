package com.edutech.exam.domain.port.in;

import com.edutech.exam.domain.readmodel.SaveAnswerResult;

import java.util.UUID;

public interface SaveAnswerUseCase {

    SaveAnswerResult save(
            UUID sessionId,
            UUID studentId,
            UUID questionId,
            String response,
            String idempotencyKey
    );
}
