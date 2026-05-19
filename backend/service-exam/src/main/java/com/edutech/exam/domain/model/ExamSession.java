package com.edutech.exam.domain.model;

import com.edutech.exam.domain.event.ExamStartedEvent;
import com.edutech.exam.domain.event.ExamSubmittedEvent;
import com.edutech.exam.domain.event.GradingCompletedEvent;
import com.edutech.exam.domain.event.ResultPublishedEvent;
import com.edutech.exam.domain.event.TabSwitchDetectedEvent;
import com.edutech.exam.domain.model.enums.ExamSessionState;
import com.edutech.exam.domain.model.enums.ViolationSeverity;
import com.edutech.exam.domain.model.enums.ViolationType;
import com.edutech.exam.domain.model.vo.GradingResult;
import com.edutech.exam.domain.model.vo.TabSwitchCount;
import com.edutech.exam.domain.policy.AntiCheatPolicy;
import com.edutech.shared.domain.AggregateRoot;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Getter
public class ExamSession extends AggregateRoot {

    private UUID sessionId;
    private UUID examTemplateId;
    private UUID courseId;
    private UUID studentId;
    private Instant scheduledStart;
    private Instant scheduledEnd;
    private Instant actualStart;
    private Instant actualSubmit;
    private TabSwitchCount tabSwitchCount = new TabSwitchCount(0);
    private ExamSessionState state = ExamSessionState.SCHEDULED;
    private final List<ExamViolation> violations = new ArrayList<>();
    private GradingResult gradingResult;
    private String deviceId;
    private boolean locked;

    protected ExamSession() {
    }

    public static ExamSession reconstitute(
            UUID sessionId,
            UUID examTemplateId,
            UUID courseId,
            UUID studentId,
            Instant scheduledStart,
            Instant scheduledEnd,
            Instant actualStart,
            Instant actualSubmit,
            TabSwitchCount tabSwitchCount,
            ExamSessionState state,
            List<ExamViolation> violations,
            GradingResult gradingResult,
            String deviceId,
            boolean locked
    ) {
        ExamSession session = new ExamSession();
        session.sessionId = Objects.requireNonNull(sessionId);
        session.examTemplateId = Objects.requireNonNull(examTemplateId);
        session.courseId = Objects.requireNonNull(courseId);
        session.studentId = Objects.requireNonNull(studentId);
        session.scheduledStart = Objects.requireNonNull(scheduledStart);
        session.scheduledEnd = Objects.requireNonNull(scheduledEnd);
        session.actualStart = actualStart;
        session.actualSubmit = actualSubmit;
        session.tabSwitchCount = tabSwitchCount != null ? tabSwitchCount : new TabSwitchCount(0);
        session.state = state != null ? state : ExamSessionState.SCHEDULED;
        session.violations.clear();
        if (violations != null) {
            session.violations.addAll(violations);
        }
        session.gradingResult = gradingResult;
        session.deviceId = deviceId;
        session.locked = locked;
        return session;
    }

    public static ExamSession schedule(
            UUID sessionId,
            UUID examTemplateId,
            UUID courseId,
            UUID studentId,
            Instant scheduledStart,
            Instant scheduledEnd
    ) {
        ExamSession session = new ExamSession();
        session.sessionId = Objects.requireNonNull(sessionId);
        session.examTemplateId = Objects.requireNonNull(examTemplateId);
        session.courseId = Objects.requireNonNull(courseId);
        session.studentId = Objects.requireNonNull(studentId);
        session.scheduledStart = Objects.requireNonNull(scheduledStart);
        session.scheduledEnd = Objects.requireNonNull(scheduledEnd);
        session.state = ExamSessionState.SCHEDULED;
        return session;
    }

    public void start(String deviceId, String ssid, String clientIp) {
        if (!canStart()) {
            throw new IllegalStateException("Exam session cannot be started in state " + state);
        }
        this.deviceId = deviceId;
        this.actualStart = Instant.now();
        transitionTo(ExamSessionState.IN_PROGRESS);
        registerEvent(new ExamStartedEvent(
                UUID.randomUUID(),
                actualStart,
                sessionId.toString(),
                1,
                sessionId,
                studentId,
                examTemplateId,
                courseId,
                deviceId,
                ssid,
                clientIp
        ));
    }

    public void submit() {
        if (!canSubmit()) {
            throw new IllegalStateException("Exam session cannot be submitted in state " + state);
        }
        this.actualSubmit = Instant.now();
        transitionTo(ExamSessionState.SUBMITTED);
        registerEvent(new ExamSubmittedEvent(
                UUID.randomUUID(),
                actualSubmit,
                sessionId.toString(),
                nextVersion(),
                sessionId,
                studentId,
                courseId
        ));
    }

    public void forceSubmit() {
        if (state == ExamSessionState.IN_PROGRESS) {
            submit();
        }
    }

    public ExamViolation addViolation(ViolationType type, ViolationSeverity severity) {
        ExamViolation violation = ExamViolation.of(type, severity);
        violations.add(violation);
        if (type == ViolationType.TAB_SWITCH) {
            tabSwitchCount = tabSwitchCount.increment();
            registerEvent(new TabSwitchDetectedEvent(
                    UUID.randomUUID(),
                    violation.detectedAt(),
                    sessionId.toString(),
                    nextVersion(),
                    sessionId,
                    studentId,
                    tabSwitchCount.count()
            ));
            if (tabSwitchCount.count() >= AntiCheatPolicy.LOCK_THRESHOLD) {
                lock();
            }
        }
        if (severity == ViolationSeverity.LOCK) {
            lock();
        }
        return violation;
    }

    public void beginGrading() {
        transitionTo(ExamSessionState.GRADING);
    }

    public void completeGrading(GradingResult result) {
        this.gradingResult = Objects.requireNonNull(result);
        transitionTo(ExamSessionState.GRADED);
        registerEvent(new GradingCompletedEvent(
                UUID.randomUUID(),
                Instant.now(),
                sessionId.toString(),
                nextVersion(),
                sessionId,
                studentId,
                courseId,
                result
        ));
    }

    public void publishResult() {
        if (state != ExamSessionState.GRADED) {
            throw new IllegalStateException("Results can only be published from GRADED state");
        }
        transitionTo(ExamSessionState.PUBLISHED);
        registerEvent(new ResultPublishedEvent(
                UUID.randomUUID(),
                Instant.now(),
                sessionId.toString(),
                nextVersion(),
                sessionId,
                studentId,
                gradingResult
        ));
    }

    public void resetToSubmitted() {
        transitionTo(ExamSessionState.SUBMITTED);
        gradingResult = null;
    }

    public void lock() {
        this.locked = true;
    }

    public boolean canStart() {
        return state == ExamSessionState.SCHEDULED || state == ExamSessionState.READY;
    }

    public boolean canSubmit() {
        return state == ExamSessionState.IN_PROGRESS && !locked;
    }

    public boolean isInProgress() {
        return state == ExamSessionState.IN_PROGRESS;
    }

    public boolean hasEssayQuestions() {
        return false;
    }

    public void markReady() {
        transitionTo(ExamSessionState.READY);
    }

    private void transitionTo(ExamSessionState target) {
        if (!isValidTransition(state, target)) {
            throw new IllegalStateException("Invalid transition from " + state + " to " + target);
        }
        state = target;
    }

    private static boolean isValidTransition(ExamSessionState from, ExamSessionState to) {
        return switch (from) {
            case SCHEDULED -> to == ExamSessionState.READY || to == ExamSessionState.IN_PROGRESS;
            case READY -> to == ExamSessionState.IN_PROGRESS;
            case IN_PROGRESS -> to == ExamSessionState.SUBMITTED;
            case SUBMITTED -> to == ExamSessionState.GRADING;
            case GRADING -> to == ExamSessionState.GRADED || to == ExamSessionState.SUBMITTED;
            case GRADED -> to == ExamSessionState.PUBLISHED;
            case PUBLISHED -> false;
        };
    }

    private int nextVersion() {
        return violations.size() + 1;
    }
}
