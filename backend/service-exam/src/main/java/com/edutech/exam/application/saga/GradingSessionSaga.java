package com.edutech.exam.application.saga;

import com.edutech.exam.application.event.GradingCompletedEventHandler;
import com.edutech.exam.domain.event.GradingCompletedEvent;
import com.edutech.exam.domain.model.Answer;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.Question;
import com.edutech.exam.domain.model.vo.GradingResult;
import com.edutech.exam.domain.policy.GradingPolicy;
import com.edutech.exam.domain.port.out.ExamEventPublisher;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class GradingSessionSaga {

    private final ExamSessionRepository sessionRepository;
    private final ExamEventPublisher eventPublisher;
    private final GradingCompletedEventHandler gradingCompletedEventHandler;

    @Transactional
    public void start(UUID sessionId, List<Question> questions, List<Answer> answers) {
        GradingPolicy.aggregate(questions, answers);
        log.info("Grading saga started for session {}", sessionId);
    }

    @Transactional
    public GradingResult completeManualGrading(UUID sessionId, List<Question> questions, List<Answer> answers) {
        ExamSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalStateException("Exam session not found: " + sessionId));

        GradingResult result = GradingPolicy.aggregate(questions, answers);
        session.completeGrading(result);
        sessionRepository.save(session);

        List<GradingCompletedEvent> events = session.popEvents().stream()
                .filter(GradingCompletedEvent.class::isInstance)
                .map(GradingCompletedEvent.class::cast)
                .toList();

        events.forEach(event -> {
            eventPublisher.publish(event);
            gradingCompletedEventHandler.handle(event);
        });

        return result;
    }

    @Transactional
    public void compensate(UUID sessionId) {
        ExamSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalStateException("Exam session not found: " + sessionId));
        session.resetToSubmitted();
        sessionRepository.save(session);
        log.warn("Grading saga compensated for session {}, reset to SUBMITTED", sessionId);
    }

    @Transactional
    public void fail(UUID sessionId, Exception cause) {
        log.error("Grading saga failed for session {}", sessionId, cause);
        compensate(sessionId);
    }
}
