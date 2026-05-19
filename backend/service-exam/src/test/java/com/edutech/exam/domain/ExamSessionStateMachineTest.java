package com.edutech.exam.domain;

import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.enums.ExamSessionState;
import com.edutech.exam.domain.model.enums.ViolationSeverity;
import com.edutech.exam.domain.model.enums.ViolationType;
import com.edutech.exam.domain.model.vo.GradingResult;
import com.edutech.exam.domain.policy.AntiCheatPolicy;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExamSessionStateMachineTest {

    @Test
    void scheduledToInProgress_viaReady() {
        ExamSession session = scheduledSession();
        session.markReady();
        assertThat(session.getState()).isEqualTo(ExamSessionState.READY);
        session.start("device", "wifi", "10.0.0.1");
        assertThat(session.getState()).isEqualTo(ExamSessionState.IN_PROGRESS);
    }

    @Test
    void scheduledToInProgress_direct() {
        ExamSession session = scheduledSession();
        session.start("device", "wifi", "10.0.0.1");
        assertThat(session.getState()).isEqualTo(ExamSessionState.IN_PROGRESS);
    }

    @Test
    void invalidTransition_submitFromScheduled() {
        ExamSession session = scheduledSession();
        assertThatThrownBy(session::submit).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void submittedToGradingToGradedToPublished() {
        ExamSession session = inProgressSession();
        session.submit();
        assertThat(session.getState()).isEqualTo(ExamSessionState.SUBMITTED);

        session.beginGrading();
        assertThat(session.getState()).isEqualTo(ExamSessionState.GRADING);

        session.completeGrading(GradingResult.of(7.0, 10.0, Map.of()));
        assertThat(session.getState()).isEqualTo(ExamSessionState.GRADED);

        session.publishResult();
        assertThat(session.getState()).isEqualTo(ExamSessionState.PUBLISHED);
    }

    @Test
    void gradingCompensation_resetToSubmitted() {
        ExamSession session = inProgressSession();
        session.submit();
        session.beginGrading();
        session.resetToSubmitted();
        assertThat(session.getState()).isEqualTo(ExamSessionState.SUBMITTED);
        assertThat(session.getGradingResult()).isNull();
    }

    @Test
    void tabSwitchLock_preventsSubmit() {
        ExamSession session = inProgressSession();
        for (int i = 0; i < AntiCheatPolicy.LOCK_THRESHOLD; i++) {
            session.addViolation(ViolationType.TAB_SWITCH, ViolationSeverity.LOW);
        }
        assertThat(session.isLocked()).isTrue();
        assertThat(session.canSubmit()).isFalse();
    }

    private static ExamSession scheduledSession() {
        Instant start = Instant.now().minus(5, ChronoUnit.MINUTES);
        Instant end = Instant.now().plus(55, ChronoUnit.MINUTES);
        return ExamSession.schedule(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                start,
                end
        );
    }

    private static ExamSession inProgressSession() {
        ExamSession session = scheduledSession();
        session.start("device", "wifi", "10.0.0.1");
        return session;
    }
}
