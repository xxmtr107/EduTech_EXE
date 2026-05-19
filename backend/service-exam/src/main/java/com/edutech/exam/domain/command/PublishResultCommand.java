package com.edutech.exam.domain.command;

import java.util.UUID;

public record PublishResultCommand(
        UUID sessionId,
        UUID publisherId
) {
}
