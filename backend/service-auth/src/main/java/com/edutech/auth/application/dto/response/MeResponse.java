package com.edutech.auth.application.dto.response;

import java.util.Set;
import java.util.UUID;

public record MeResponse(
        UUID userId,
        String email,
        Set<String> roles,
        Set<String> permissions,
        String deviceId
) {
}
