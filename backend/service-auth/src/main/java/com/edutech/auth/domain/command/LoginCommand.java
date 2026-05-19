package com.edutech.auth.domain.command;

public record LoginCommand(
        String email,
        String password,
        String deviceId,
        String ipAddress,
        String userAgent
) {
}
