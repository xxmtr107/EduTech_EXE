package com.edutech.exam.application.command;

import java.util.UUID;

public record AutoSubmitCommand(
        UUID sessionId
) {
}
