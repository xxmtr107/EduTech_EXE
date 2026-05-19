package com.edutech.exam.application.query.handler;

import com.edutech.exam.application.query.GetExamResultQuery;
import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.port.in.GetExamResultUseCase;
import com.edutech.exam.domain.port.out.ExamResultViewRepository;
import com.edutech.exam.domain.readmodel.ExamResultView;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetExamResultQueryHandler implements GetExamResultUseCase {

    private final ExamResultViewRepository examResultViewRepository;

    public ExamResultView handle(GetExamResultQuery query) {
        return getResult(query.sessionId(), query.studentId());
    }

    @Override
    public ExamResultView getResult(UUID sessionId, UUID studentId) {
        return examResultViewRepository.findBySessionAndStudent(sessionId, studentId)
                .orElseThrow(() -> new NotFoundException("Exam result not found"));
    }
}
