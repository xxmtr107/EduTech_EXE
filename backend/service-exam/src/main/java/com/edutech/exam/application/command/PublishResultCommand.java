package com.edutech.exam.application.command;

import java.util.UUID;

public record PublishResultCommand(
        UUID sessionId,
        UUID lecturerId
) {
}
