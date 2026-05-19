package com.edutech.exam.application.command.handler;

import com.edutech.exam.application.command.SubmitExamCommand;
import com.edutech.exam.application.event.GradingCompletedEventHandler;
import com.edutech.exam.application.saga.GradingSessionSaga;
import com.edutech.exam.domain.event.GradingCompletedEvent;
import com.edutech.exam.common.exception.BusinessException;
import com.edutech.exam.common.exception.ForbiddenException;
import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.model.Answer;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.Question;
import com.edutech.exam.domain.model.vo.GradingResult;
import com.edutech.exam.domain.policy.GradingPolicy;
import com.edutech.exam.domain.port.in.SubmitExamUseCase;
import com.edutech.exam.domain.port.out.AnswerRepository;
import com.edutech.exam.domain.port.out.ExamEventPublisher;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.exam.domain.port.out.QuestionRepository;
import com.edutech.exam.domain.port.out.SessionCachePort;
import com.edutech.shared.domain.UseCase;
import com.edutech.shared.messaging.event.ExamSubmittedIntegrationEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class SubmitExamCommandHandler implements SubmitExamUseCase {

    private final ExamSessionRepository sessionRepository;
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final ExamEventPublisher eventPublisher;
    private final SessionCachePort sessionCachePort;
    private final GradingSessionSaga gradingSessionSaga;
    private final GradingCompletedEventHandler gradingCompletedEventHandler;

    @Transactional
    public void handle(SubmitExamCommand command) {
        submit(command.sessionId(), command.studentId());
    }

    @Override
    @Transactional
    public void submit(UUID sessionId, UUID studentId) {
        ExamSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("Exam session not found"));

        if (!session.getStudentId().equals(studentId)) {
            throw new ForbiddenException("Session does not belong to student");
        }
        if (!session.canSubmit()) {
            throw new BusinessException("Exam cannot be submitted in current state");
        }

        List<Answer> answers = answerRepository.findBySessionAndStudent(sessionId, studentId);
        List<UUID> questionIds = answers.stream().map(Answer::getQuestionId).distinct().toList();
        List<Question> questions = questionRepository.findByIds(questionIds);

        boolean hasEssay = questions.stream().anyMatch(Question::requiresManualGrading);
        GradingResult autoResult = GradingPolicy.aggregate(questions, answers);

        session.submit();
        session.beginGrading();
        if (!hasEssay) {
            session.completeGrading(autoResult);
        }
        sessionRepository.save(session);

        var domainEvents = session.popEvents();
        domainEvents.forEach(eventPublisher::publish);
        eventPublisher.publish(ExamSubmittedIntegrationEvent.of(
                sessionId.toString(),
                sessionId,
                studentId
        ));

        sessionCachePort.evict(studentId);

        if (hasEssay) {
            gradingSessionSaga.start(sessionId, questions, answers);
        } else {
            domainEvents.stream()
                    .filter(GradingCompletedEvent.class::isInstance)
                    .map(GradingCompletedEvent.class::cast)
                    .forEach(gradingCompletedEventHandler::handle);
        }
    }
}
