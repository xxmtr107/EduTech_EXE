package com.edutech.auth.domain.command;

public record RefreshCommand(
        String refreshToken,
        String deviceId
) {
}
