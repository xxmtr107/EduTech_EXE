package com.edutech.user.application.command;

import java.util.UUID;

public record UpdateLecturerProfileCommand(
        UUID authUserId,
        String bio,
        String officeHours
) {
}
