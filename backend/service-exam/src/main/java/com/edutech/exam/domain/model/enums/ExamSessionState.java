package com.edutech.exam.domain.model.enums;

import java.util.EnumSet;
import java.util.Set;

public enum ExamSessionState {
    SCHEDULED,
    READY,
    IN_PROGRESS,
    SUBMITTED,
    GRADING,
    GRADED,
    PUBLISHED;

    private static final EnumSet<ExamSessionState> TERMINAL =
            EnumSet.of(SUBMITTED, GRADING, GRADED, PUBLISHED);

    public boolean canTransitionTo(ExamSessionState target) {
        if (this == target) {
            return false;
        }
        return switch (this) {
            case SCHEDULED -> target == READY;
            case READY -> target == IN_PROGRESS;
            case IN_PROGRESS -> target == SUBMITTED;
            case SUBMITTED -> target == GRADING;
            case GRADING -> target == GRADED;
            case GRADED -> target == PUBLISHED;
            case PUBLISHED -> false;
        };
    }

    public boolean isTerminal() {
        return TERMINAL.contains(this);
    }

    public Set<ExamSessionState> allowedTargets() {
        return EnumSet.allOf(ExamSessionState.class).stream()
                .filter(target -> canTransitionTo(target))
                .collect(java.util.stream.Collectors.toCollection(() -> EnumSet.noneOf(ExamSessionState.class)));
    }
}
