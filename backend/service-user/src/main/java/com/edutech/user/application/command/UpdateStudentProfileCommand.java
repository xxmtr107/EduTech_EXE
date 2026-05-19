package com.edutech.user.application.command;

import java.util.UUID;

public record UpdateStudentProfileCommand(
        UUID authUserId,
        String phone,
        String avatarUrl
) {
}
