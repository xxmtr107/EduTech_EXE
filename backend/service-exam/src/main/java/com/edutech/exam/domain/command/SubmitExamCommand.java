package com.edutech.exam.domain.command;

import java.util.UUID;

public record SubmitExamCommand(
        UUID sessionId,
        UUID studentId
) {
}
