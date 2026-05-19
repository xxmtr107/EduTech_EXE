package com.edutech.auth.application.command.handler;

import com.edutech.auth.common.exception.UnauthorizedException;
import com.edutech.auth.common.util.TokenHashUtil;
import com.edutech.auth.domain.command.RefreshCommand;
import com.edutech.auth.domain.model.RefreshToken;
import com.edutech.auth.domain.model.User;
import com.edutech.auth.domain.model.vo.AuthTokens;
import com.edutech.auth.domain.port.in.RefreshTokenUseCase;
import com.edutech.auth.domain.port.out.AccessTokenPort;
import com.edutech.auth.domain.port.out.RefreshTokenRepository;
import com.edutech.auth.domain.port.out.UserRepository;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@UseCase
@RequiredArgsConstructor
public class RefreshTokenCommandHandler implements RefreshTokenUseCase {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final AccessTokenPort accessTokenPort;

    @Value("${edutech.auth.jwt.refresh-token-ttl-days:7}")
    private int refreshTokenTtlDays;

    @Override
    @Transactional
    public AuthTokens refresh(RefreshCommand command) {
        String hash = TokenHashUtil.sha256(command.refreshToken());
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!existing.isValid()) {
            throw new UnauthorizedException("Refresh token expired or revoked");
        }

        User user = userRepository.findById(existing.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        if (user.isLocked()) {
            throw new UnauthorizedException("Account is locked");
        }

        existing.revoke();
        refreshTokenRepository.save(existing);

        AccessTokenPort.IssuedAccessToken access = accessTokenPort.issue(user, command.deviceId());
        String rawRefresh = UUID.randomUUID().toString();
        String newHash = TokenHashUtil.sha256(rawRefresh);

        RefreshToken rotated = new RefreshToken(
                UUID.randomUUID(),
                newHash,
                user.getUserId(),
                command.deviceId(),
                Instant.now().plus(refreshTokenTtlDays, ChronoUnit.DAYS)
        );
        refreshTokenRepository.save(rotated);

        return AuthTokens.bearer(access.token(), rawRefresh, access.expiresInSeconds());
    }
}
