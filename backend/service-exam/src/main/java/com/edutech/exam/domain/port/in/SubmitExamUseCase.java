package com.edutech.exam.domain.port.in;

import java.util.UUID;

public interface SubmitExamUseCase {

    void submit(UUID sessionId, UUID studentId);
}
