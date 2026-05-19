package com.edutech.exam.application.command.handler;

import com.edutech.exam.application.command.StartExamCommand;
import com.edutech.exam.common.exception.BusinessException;
import com.edutech.exam.common.exception.ConflictException;
import com.edutech.exam.common.exception.ForbiddenException;
import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.ExamTemplate;
import com.edutech.exam.domain.model.Question;
import com.edutech.exam.domain.model.QuestionBank;
import com.edutech.exam.domain.model.vo.EncryptedContent;
import com.edutech.exam.domain.policy.ExamAccessPolicy;
import com.edutech.exam.domain.port.in.StartExamUseCase;
import com.edutech.exam.domain.port.out.EncryptionPort;
import com.edutech.exam.domain.port.out.ExamEventPublisher;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.exam.domain.port.out.ExamTemplateRepository;
import com.edutech.exam.domain.port.out.QuestionBankRepository;
import com.edutech.exam.domain.port.out.SessionCachePort;
import com.edutech.exam.domain.readmodel.ActiveSessionView;
import com.edutech.exam.domain.readmodel.StartExamResult;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class StartExamCommandHandler implements StartExamUseCase {

    private static final Duration SESSION_CACHE_TTL = Duration.ofHours(4);

    private final ExamTemplateRepository templateRepository;
    private final QuestionBankRepository questionBankRepository;
    private final ExamSessionRepository sessionRepository;
    private final SessionCachePort sessionCachePort;
    private final EncryptionPort encryptionPort;
    private final ExamEventPublisher eventPublisher;

    @Transactional
    public StartExamResult handle(StartExamCommand command) {
        return start(
                command.examTemplateId(),
                command.studentId(),
                command.courseId(),
                command.deviceId(),
                command.ssid(),
                command.clientIp()
        );
    }

    @Override
    @Transactional
    public StartExamResult start(
            UUID examTemplateId,
            UUID studentId,
            UUID courseId,
            String deviceId,
            String ssid,
            String clientIp
    ) {
        Instant now = Instant.now();
        ExamTemplate template = templateRepository.findById(examTemplateId)
                .orElseThrow(() -> new NotFoundException("Exam template not found"));

        try {
            ExamAccessPolicy.validateAccess(template, studentId, now);
        } catch (IllegalStateException ex) {
            throw new ForbiddenException(ex.getMessage());
        }

        if (!template.getCourseId().equals(courseId)) {
            throw new ForbiddenException("Course does not match exam template");
        }

        if (sessionCachePort.findActiveSession(studentId).isPresent()) {
            throw new ConflictException("Student already has an active exam session");
        }

        if (sessionRepository.findActiveByStudent(studentId).isPresent()) {
            throw new ConflictException("Student already has an active exam session");
        }

        QuestionBank bank = questionBankRepository.findById(template.getQuestionBankId())
                .orElseThrow(() -> new NotFoundException("Question bank not found"));

        List<Question> generated = bank.generateExam(template.getQuestionCount(), null);
        if (generated.isEmpty()) {
            throw new BusinessException("Question bank has no questions for this exam");
        }

        UUID sessionId = UUID.randomUUID();
        ExamSession session = ExamSession.schedule(
                sessionId,
                examTemplateId,
                courseId,
                studentId,
                template.getScheduledStart(),
                template.getScheduledEnd()
        );
        session.start(deviceId, ssid, clientIp);
        sessionRepository.save(session);

        List<StartExamResult.ExamQuestionView> views = new ArrayList<>();
        int order = 1;
        for (Question question : generated) {
            EncryptedContent encrypted = encryptionPort.encrypt(question.getStem());
            question.applyEncryption(encrypted, encryptionPort.encrypt(String.join("|", question.getOptions())));
            views.add(new StartExamResult.ExamQuestionView(
                    question.getQuestionId(),
                    order++,
                    question.getType().name(),
                    encrypted
            ));
        }

        Instant deadline = session.getActualStart().plusSeconds(template.getDurationMinutes() * 60L);
        ActiveSessionView cacheView = new ActiveSessionView(
                sessionId,
                examTemplateId,
                courseId,
                studentId,
                session.getState(),
                session.getActualStart(),
                deadline,
                session.getTabSwitchCount().count(),
                session.isLocked()
        );
        sessionCachePort.cacheActiveSession(studentId, cacheView, SESSION_CACHE_TTL);

        session.popEvents().forEach(eventPublisher::publish);

        return new StartExamResult(
                sessionId,
                examTemplateId,
                courseId,
                template.getScheduledEnd(),
                views,
                false
        );
    }
}
