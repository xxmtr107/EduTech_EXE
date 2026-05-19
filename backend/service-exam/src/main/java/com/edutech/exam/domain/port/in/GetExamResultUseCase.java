package com.edutech.exam.domain.port.in;

import com.edutech.exam.domain.readmodel.ExamResultView;

import java.util.UUID;

public interface GetExamResultUseCase {

    ExamResultView getResult(UUID sessionId, UUID studentId);
}
