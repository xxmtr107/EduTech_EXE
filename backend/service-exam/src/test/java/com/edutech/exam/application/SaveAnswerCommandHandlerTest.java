package com.edutech.exam.application;

import com.edutech.exam.application.command.handler.SaveAnswerCommandHandler;
import com.edutech.exam.domain.model.Answer;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.port.out.AnswerRepository;
import com.edutech.exam.domain.port.out.ExamEventStore;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.exam.domain.port.out.IdempotencyPort;
import com.edutech.exam.domain.readmodel.SaveAnswerResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SaveAnswerCommandHandlerTest {

    @Mock
    private ExamSessionRepository sessionRepository;
    @Mock
    private AnswerRepository answerRepository;
    @Mock
    private IdempotencyPort idempotencyPort;
    @Mock
    private ExamEventStore eventStore;

    private SaveAnswerCommandHandler handler;

    private final UUID sessionId = UUID.randomUUID();
    private final UUID studentId = UUID.randomUUID();
    private final UUID questionId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        handler = new SaveAnswerCommandHandler(sessionRepository, answerRepository, idempotencyPort, eventStore);
    }

    @Test
    void save_returnsCachedResult_whenIdempotencyKeySeen() {
        String key = sessionId + ":" + questionId + ":key-1";
        SaveAnswerResult cached = new SaveAnswerResult(UUID.randomUUID(), sessionId, questionId, Instant.now(), true);
        when(idempotencyPort.getCached(key)).thenReturn(Optional.of(cached));

        SaveAnswerResult result = handler.save(sessionId, studentId, questionId, "A", "key-1");

        assertThat(result.duplicate()).isTrue();
        verify(answerRepository, never()).save(any());
    }

    @Test
    void save_persistsAnswerAndEvent_onFirstCall() {
        String idemKey = "key-2";
        when(idempotencyPort.getCached(any())).thenReturn(Optional.empty());
        when(idempotencyPort.tryAcquire(any(), any())).thenReturn(true);

        ExamSession session = ExamSession.schedule(
                sessionId, UUID.randomUUID(), UUID.randomUUID(), studentId,
                Instant.now().minus(10, ChronoUnit.MINUTES),
                Instant.now().plus(50, ChronoUnit.MINUTES)
        );
        session.start("d", "wifi", "10.0.0.1");
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(answerRepository.findBySessionAndQuestion(sessionId, questionId)).thenReturn(Optional.empty());
        when(answerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        SaveAnswerResult result = handler.save(sessionId, studentId, questionId, "B", idemKey);

        assertThat(result.duplicate()).isFalse();
        verify(eventStore).append(eq(sessionId), any());
        verify(idempotencyPort).cache(any(), any(), any());
    }
}
