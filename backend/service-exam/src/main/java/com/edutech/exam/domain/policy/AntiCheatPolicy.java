package com.edutech.exam.domain.policy;

import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.enums.ViolationSeverity;
import com.edutech.exam.domain.model.enums.ViolationType;
import com.edutech.exam.domain.model.vo.TabSwitchCount;

public final class AntiCheatPolicy {

    public static final int MEDIUM_THRESHOLD = 3;
    public static final int HIGH_THRESHOLD = 5;
    public static final int LOCK_THRESHOLD = 10;

    private AntiCheatPolicy() {
    }

    public static ViolationSeverity evaluateTabSwitch(TabSwitchCount count) {
        int value = count.count();
        if (value >= LOCK_THRESHOLD) {
            return ViolationSeverity.LOCK;
        }
        if (value >= HIGH_THRESHOLD) {
            return ViolationSeverity.HIGH;
        }
        if (value >= MEDIUM_THRESHOLD) {
            return ViolationSeverity.MEDIUM;
        }
        return ViolationSeverity.LOW;
    }

    public static void applyTabSwitch(ExamSession session) {
        session.addViolation(ViolationType.TAB_SWITCH, evaluateTabSwitch(session.getTabSwitchCount()));
        if (session.getTabSwitchCount().count() >= LOCK_THRESHOLD) {
            session.lock();
        }
    }
}
