package com.edutech.exam.application;

import com.edutech.exam.application.command.handler.SubmitExamCommandHandler;
import com.edutech.exam.application.event.GradingCompletedEventHandler;
import com.edutech.exam.application.saga.GradingSessionSaga;
import com.edutech.exam.domain.model.Answer;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.Question;
import com.edutech.exam.domain.model.enums.DifficultyLevel;
import com.edutech.exam.domain.model.enums.ExamSessionState;
import com.edutech.exam.domain.model.enums.QuestionType;
import com.edutech.exam.domain.port.out.AnswerRepository;
import com.edutech.exam.domain.port.out.ExamEventPublisher;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.exam.domain.port.out.QuestionRepository;
import com.edutech.exam.domain.port.out.SessionCachePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubmitExamCommandHandlerTest {

    @Mock
    private ExamSessionRepository sessionRepository;
    @Mock
    private AnswerRepository answerRepository;
    @Mock
    private QuestionRepository questionRepository;
    @Mock
    private ExamEventPublisher eventPublisher;
    @Mock
    private SessionCachePort sessionCachePort;
    @Mock
    private GradingSessionSaga gradingSessionSaga;
    @Mock
    private GradingCompletedEventHandler gradingCompletedEventHandler;

    private SubmitExamCommandHandler handler;

    private final UUID sessionId = UUID.randomUUID();
    private final UUID studentId = UUID.randomUUID();
    private final UUID questionId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        handler = new SubmitExamCommandHandler(
                sessionRepository,
                answerRepository,
                questionRepository,
                eventPublisher,
                sessionCachePort,
                gradingSessionSaga,
                gradingCompletedEventHandler
        );
    }

    @Test
    void submit_autoGradesMcqAndPublishesEvents() {
        ExamSession session = ExamSession.schedule(
                sessionId, UUID.randomUUID(), UUID.randomUUID(), studentId,
                Instant.now().minus(10, ChronoUnit.MINUTES),
                Instant.now().plus(50, ChronoUnit.MINUTES)
        );
        session.start("d", "wifi", "10.0.0.1");

        Question question = new Question(
                questionId, QuestionType.MCQ, DifficultyLevel.EASY,
                "Q?", List.of("A", "B"), "b", 5.0
        );
        Answer answer = new Answer(UUID.randomUUID(), sessionId, questionId, studentId);
        answer.save("b", "idem", Instant.now());

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(answerRepository.findBySessionAndStudent(sessionId, studentId)).thenReturn(List.of(answer));
        when(questionRepository.findByIds(List.of(questionId))).thenReturn(List.of(question));
        when(sessionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handler.submit(sessionId, studentId);

        ArgumentCaptor<ExamSession> saved = ArgumentCaptor.forClass(ExamSession.class);
        verify(sessionRepository).save(saved.capture());
        assertThat(saved.getValue().getState()).isEqualTo(ExamSessionState.GRADED);
        verify(eventPublisher, atLeastOnce()).publish(any());
        verify(sessionCachePort).evict(studentId);
        verify(gradingCompletedEventHandler).handle(any());
    }
}
