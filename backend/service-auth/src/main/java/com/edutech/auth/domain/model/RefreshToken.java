package com.edutech.auth.domain.model;

import com.edutech.auth.domain.model.vo.UserId;
import lombok.Getter;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
public class RefreshToken {

    private final UUID id;
    private final String tokenHash;
    private final UserId userId;
    private final String deviceId;
    private final Instant expiresAt;
    private boolean revoked;

    public RefreshToken(UUID id, String tokenHash, UserId userId, String deviceId, Instant expiresAt) {
        this.id = Objects.requireNonNull(id);
        this.tokenHash = Objects.requireNonNull(tokenHash);
        this.userId = Objects.requireNonNull(userId);
        this.deviceId = deviceId;
        this.expiresAt = Objects.requireNonNull(expiresAt);
        this.revoked = false;
    }

    public void revoke() {
        this.revoked = true;
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public boolean isValid() {
        return !revoked && !isExpired();
    }
}
