package com.edutech.exam.domain.command;

import java.util.UUID;

public record GetActiveSessionQuery(
        UUID studentId
) {
}
