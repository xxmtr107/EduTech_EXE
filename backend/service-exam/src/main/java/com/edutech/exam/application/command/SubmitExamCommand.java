package com.edutech.exam.application.command;

import java.util.UUID;

public record SubmitExamCommand(
        UUID sessionId,
        UUID studentId
) {
}
