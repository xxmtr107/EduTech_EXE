package com.edutech.exam.application;

import com.edutech.exam.application.command.handler.StartExamCommandHandler;
import com.edutech.exam.common.exception.ConflictException;
import com.edutech.exam.common.exception.ForbiddenException;
import com.edutech.exam.domain.model.ExamTemplate;
import com.edutech.exam.domain.model.Question;
import com.edutech.exam.domain.model.QuestionBank;
import com.edutech.exam.domain.model.enums.DifficultyLevel;
import com.edutech.exam.domain.model.enums.QuestionType;
import com.edutech.exam.domain.model.vo.EncryptedContent;
import com.edutech.exam.domain.port.out.EncryptionPort;
import com.edutech.exam.domain.port.out.ExamEventPublisher;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.exam.domain.port.out.ExamTemplateRepository;
import com.edutech.exam.domain.port.out.QuestionBankRepository;
import com.edutech.exam.domain.port.out.SessionCachePort;
import com.edutech.exam.domain.readmodel.ActiveSessionView;
import com.edutech.exam.domain.readmodel.StartExamResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StartExamCommandHandlerTest {

    @Mock
    private ExamTemplateRepository templateRepository;
    @Mock
    private QuestionBankRepository questionBankRepository;
    @Mock
    private ExamSessionRepository sessionRepository;
    @Mock
    private SessionCachePort sessionCachePort;
    @Mock
    private EncryptionPort encryptionPort;
    @Mock
    private ExamEventPublisher eventPublisher;

    private StartExamCommandHandler handler;

    private final UUID templateId = UUID.randomUUID();
    private final UUID courseId = UUID.randomUUID();
    private final UUID studentId = UUID.randomUUID();
    private final UUID bankId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        handler = new StartExamCommandHandler(
                templateRepository,
                questionBankRepository,
                sessionRepository,
                sessionCachePort,
                encryptionPort,
                eventPublisher
        );
    }

    @Test
    void start_rejectsWhenActiveSessionExists() {
        when(templateRepository.findById(templateId)).thenReturn(Optional.of(publishedTemplate()));
        when(sessionCachePort.findActiveSession(studentId)).thenReturn(Optional.of(
                new ActiveSessionView(UUID.randomUUID(), templateId, courseId, studentId,
                        com.edutech.exam.domain.model.enums.ExamSessionState.IN_PROGRESS,
                        Instant.now(), Instant.now().plus(1, ChronoUnit.HOURS), 0, false)
        ));

        assertThatThrownBy(() -> handler.start(templateId, studentId, courseId, "d", "wifi", "10.0.0.1"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void start_rejectsUnpublishedTemplate() {
        ExamTemplate unpublished = new ExamTemplate(
                templateId, courseId, bankId, "Midterm", 60, 5,
                Instant.now().minus(1, ChronoUnit.HOURS),
                Instant.now().plus(2, ChronoUnit.HOURS),
                false
        );
        when(templateRepository.findById(templateId)).thenReturn(Optional.of(unpublished));

        assertThatThrownBy(() -> handler.start(templateId, studentId, courseId, "d", "wifi", "10.0.0.1"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void start_success_encryptsAndPublishes() {
        when(templateRepository.findById(templateId)).thenReturn(Optional.of(publishedTemplate()));
        when(sessionCachePort.findActiveSession(studentId)).thenReturn(Optional.empty());
        when(sessionRepository.findActiveByStudent(studentId)).thenReturn(Optional.empty());
        Question question = new Question(
                UUID.randomUUID(), QuestionType.MCQ, DifficultyLevel.EASY,
                "2+2?", List.of("3", "4"), "4", 1.0
        );
        when(questionBankRepository.findById(bankId)).thenReturn(Optional.of(
                new QuestionBank(bankId, courseId, "Math", List.of(question))
        ));
        when(encryptionPort.encrypt(any(String.class)))
                .thenReturn(new EncryptedContent(new byte[]{1}, new byte[]{2}, new byte[]{3}));
        when(sessionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        StartExamResult result = handler.start(templateId, studentId, courseId, "device", "wifi", "10.0.0.1");

        assertThat(result.sessionId()).isNotNull();
        assertThat(result.questions()).hasSize(1);
        verify(eventPublisher).publish(any());
        verify(sessionCachePort).cacheActiveSession(any(), any(), any());
        verify(encryptionPort).encrypt("2+2?");
    }

    private ExamTemplate publishedTemplate() {
        return new ExamTemplate(
                templateId,
                courseId,
                bankId,
                "Midterm",
                60,
                1,
                Instant.now().minus(1, ChronoUnit.HOURS),
                Instant.now().plus(2, ChronoUnit.HOURS),
                true
        );
    }
}
