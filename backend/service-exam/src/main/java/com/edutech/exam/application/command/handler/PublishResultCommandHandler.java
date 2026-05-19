package com.edutech.exam.application.command.handler;

import com.edutech.exam.application.command.PublishResultCommand;
import com.edutech.exam.common.exception.BusinessException;
import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.enums.ExamSessionState;
import com.edutech.exam.domain.port.in.PublishResultUseCase;
import com.edutech.exam.domain.port.out.ExamEventPublisher;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class PublishResultCommandHandler implements PublishResultUseCase {

    private final ExamSessionRepository sessionRepository;
    private final ExamEventPublisher eventPublisher;

    @Transactional
    public void handle(PublishResultCommand command) {
        publish(command.sessionId(), command.lecturerId());
    }

    @Override
    @Transactional
    public void publish(UUID sessionId, UUID lecturerId) {
        ExamSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("Exam session not found"));

        if (session.getState() != ExamSessionState.GRADED) {
            throw new BusinessException("Results can only be published for graded sessions");
        }
        if (lecturerId == null) {
            throw new BusinessException("Lecturer id is required");
        }

        session.publishResult();
        sessionRepository.save(session);
        session.popEvents().forEach(eventPublisher::publish);
    }
}
