package com.edutech.shared.security;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record JwtClaims(
        UUID userId,
        String email,
        Set<String> roles,
        Set<String> permissions,
        String deviceId,
        Instant expiresAt
) {
}
