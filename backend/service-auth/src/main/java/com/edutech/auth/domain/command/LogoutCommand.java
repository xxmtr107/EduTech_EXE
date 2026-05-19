package com.edutech.auth.domain.command;

import java.util.UUID;

public record LogoutCommand(
        UUID userId,
        String refreshToken,
        String accessTokenId
) {
}
