package com.edutech.exam.application.command.handler;

import com.edutech.exam.application.command.ReportViolationCommand;
import com.edutech.exam.common.exception.BusinessException;
import com.edutech.exam.common.exception.ForbiddenException;
import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.enums.ViolationType;
import com.edutech.exam.domain.policy.AntiCheatPolicy;
import com.edutech.exam.domain.port.in.ReportViolationUseCase;
import com.edutech.exam.domain.port.out.ExamEventPublisher;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.exam.domain.port.out.SessionCachePort;
import com.edutech.exam.domain.readmodel.ActiveSessionView;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ReportViolationCommandHandler implements ReportViolationUseCase {

    private static final Duration SESSION_CACHE_TTL = Duration.ofHours(4);

    private final ExamSessionRepository sessionRepository;
    private final ExamEventPublisher eventPublisher;
    private final SessionCachePort sessionCachePort;

    @Transactional
    public void handle(ReportViolationCommand command) {
        report(command.sessionId(), command.studentId(), command.violationType());
    }

    @Override
    @Transactional
    public void report(UUID sessionId, UUID studentId, ViolationType type) {
        ExamSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new NotFoundException("Exam session not found"));

        if (!session.getStudentId().equals(studentId)) {
            throw new ForbiddenException("Session does not belong to student");
        }
        if (!session.isInProgress()) {
            throw new BusinessException("Violations can only be reported during an active exam");
        }

        if (type == ViolationType.TAB_SWITCH) {
            AntiCheatPolicy.applyTabSwitch(session);
        } else {
            session.addViolation(type, AntiCheatPolicy.evaluateTabSwitch(session.getTabSwitchCount()));
        }

        sessionRepository.save(session);
        session.popEvents().forEach(eventPublisher::publish);

        sessionCachePort.findActiveSession(studentId).ifPresent(view -> {
            ActiveSessionView updated = new ActiveSessionView(
                    view.sessionId(),
                    view.examTemplateId(),
                    view.courseId(),
                    view.studentId(),
                    session.getState(),
                    view.startedAt(),
                    view.deadlineAt(),
                    session.getTabSwitchCount().count(),
                    session.isLocked()
            );
            sessionCachePort.cacheActiveSession(studentId, updated, SESSION_CACHE_TTL);
        });
    }
}
