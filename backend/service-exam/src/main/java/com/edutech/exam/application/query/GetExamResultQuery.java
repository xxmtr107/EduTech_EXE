package com.edutech.exam.application.query;

import java.util.UUID;

public record GetExamResultQuery(
        UUID sessionId,
        UUID studentId
) {
}
