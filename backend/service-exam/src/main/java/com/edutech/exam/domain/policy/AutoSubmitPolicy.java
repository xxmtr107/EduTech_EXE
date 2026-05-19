package com.edutech.exam.domain.policy;

import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.ExamTemplate;

import java.time.Instant;

public final class AutoSubmitPolicy {

    private AutoSubmitPolicy() {
    }

    public static boolean shouldAutoSubmit(ExamSession session, ExamTemplate template, Instant now) {
        if (!session.isInProgress()) {
            return false;
        }
        if (session.getTabSwitchCount().count() >= AntiCheatPolicy.LOCK_THRESHOLD) {
            return true;
        }
        Instant deadline = session.getActualStart()
                .plusSeconds(template.getDurationMinutes() * 60L);
        return !now.isBefore(deadline);
    }
}
