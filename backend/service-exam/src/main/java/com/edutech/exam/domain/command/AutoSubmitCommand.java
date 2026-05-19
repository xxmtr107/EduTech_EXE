package com.edutech.exam.domain.command;

import java.util.UUID;

public record AutoSubmitCommand(
        UUID sessionId
) {
}
