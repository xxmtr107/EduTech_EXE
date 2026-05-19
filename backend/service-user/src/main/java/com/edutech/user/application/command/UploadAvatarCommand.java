package com.edutech.user.application.command;

import java.util.UUID;

public record UploadAvatarCommand(
        UUID authUserId,
        String contentType,
        String fileName
) {
}
