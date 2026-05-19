package com.edutech.exam.application.command.handler;

import com.edutech.exam.application.command.AutoSubmitCommand;
import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.ExamTemplate;
import com.edutech.exam.domain.policy.AutoSubmitPolicy;
import com.edutech.exam.domain.port.in.AutoSubmitUseCase;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.exam.domain.port.out.ExamTemplateRepository;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@UseCase
@RequiredArgsConstructor
public class AutoSubmitCommandHandler implements AutoSubmitUseCase {

    private final ExamSessionRepository sessionRepository;
    private final ExamTemplateRepository templateRepository;
    @Lazy
    private final SubmitExamCommandHandler submitExamCommandHandler;

    @Transactional
    public void handle(AutoSubmitCommand command) {
        autoSubmit(new com.edutech.exam.domain.command.AutoSubmitCommand(command.sessionId()));
    }

    @Override
    @Transactional
    public void autoSubmit(com.edutech.exam.domain.command.AutoSubmitCommand command) {
        ExamSession session = sessionRepository.findById(command.sessionId())
                .orElseThrow(() -> new NotFoundException("Exam session not found"));

        ExamTemplate template = templateRepository.findById(session.getExamTemplateId())
                .orElseThrow(() -> new NotFoundException("Exam template not found"));

        if (!AutoSubmitPolicy.shouldAutoSubmit(session, template, Instant.now())) {
            return;
        }

        submitExamCommandHandler.submit(session.getSessionId(), session.getStudentId());
    }
}
