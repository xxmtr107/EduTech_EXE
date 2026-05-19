package com.edutech.exam.application.command.handler;

import com.edutech.exam.application.command.SaveAnswerCommand;
import com.edutech.exam.common.exception.BusinessException;
import com.edutech.exam.common.exception.ConflictException;
import com.edutech.exam.common.exception.ForbiddenException;
import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.event.AnswerSavedEvent;
import com.edutech.exam.domain.model.Answer;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.port.in.SaveAnswerUseCase;
import com.edutech.exam.domain.port.out.AnswerRepository;
import com.edutech.exam.domain.port.out.ExamEventStore;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.exam.domain.port.out.IdempotencyPort;
import com.edutech.exam.domain.readmodel.SaveAnswerResult;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class SaveAnswerCommandHandler implements SaveAnswerUseCase {

    private static final Duration IDEMPOTENCY_TTL = Duration.ofHours(24);

    private final ExamSessionRepository sessionRepository;
    private final AnswerRepository answerRepository;
    private final IdempotencyPort idempotencyPort;
    private final ExamEventStore eventStore;

    @Transactional
    public SaveAnswerResult handle(SaveAnswerCommand command) {
        return save(
                command.sessionId(),
                command.studentId(),
                command.questionId(),
                command.response(),
                command.idempotencyKey()
        );
    }

    @Override
    @Transactional
    public SaveAnswerResult save(
            UUID sessionId,
            UUID studentId,
            UUID questionId,
            String response,
            String idempotencyKey
    ) {
        String key = buildIdempotencyKey(sessionId, questionId, idempotencyKey);
        var cached = idempotencyPort.getCached(key);
        if (cached.isPresent()) {
            return new SaveAnswerResult(
                    cached.get().answerId(),
                    cached.get().sessionId(),
                    cached.get().questionId(),
                    cached.get().savedAt(),
                    true
            );
        }

        if (!idempotencyPort.tryAcquire(key, IDEMPOTENCY_TTL)) {
            return idempotencyPort.getCached(key)
                    .map(r -> new SaveAnswerResult(r.answerId(), r.sessionId(), r.questionId(), r.savedAt(), true))
                    .orElseThrow(() -> new ConflictException("Duplicate save in progress"));
        }

        ExamSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("Exam session not found"));

        if (!session.getStudentId().equals(studentId)) {
            throw new ForbiddenException("Session does not belong to student");
        }
        if (!session.isInProgress()) {
            throw new BusinessException("Exam session is not in progress");
        }

        Answer answer = answerRepository.findBySessionAndQuestion(sessionId, questionId)
                .orElseGet(() -> new Answer(UUID.randomUUID(), sessionId, questionId, studentId));
        answer.save(response, key, Instant.now());
        answerRepository.save(answer);

        AnswerSavedEvent event = new AnswerSavedEvent(
                UUID.randomUUID(),
                Instant.now(),
                sessionId.toString(),
                1,
                sessionId,
                questionId,
                studentId,
                key
        );
        eventStore.append(sessionId, event);

        SaveAnswerResult result = new SaveAnswerResult(
                answer.getAnswerId(),
                sessionId,
                questionId,
                answer.getSavedAt(),
                false
        );
        idempotencyPort.cache(key, result, IDEMPOTENCY_TTL);
        return result;
    }

    private String buildIdempotencyKey(UUID sessionId, UUID questionId, String idempotencyKey) {
        return sessionId + ":" + questionId + ":" + idempotencyKey;
    }
}
