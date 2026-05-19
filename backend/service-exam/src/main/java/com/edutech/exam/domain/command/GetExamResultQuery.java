package com.edutech.exam.domain.command;

import java.util.UUID;

public record GetExamResultQuery(
        UUID sessionId,
        UUID studentId
) {
}
