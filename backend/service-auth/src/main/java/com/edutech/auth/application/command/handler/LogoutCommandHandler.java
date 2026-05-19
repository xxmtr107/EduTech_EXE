package com.edutech.auth.application.command.handler;

import com.edutech.auth.common.util.TokenHashUtil;
import com.edutech.auth.domain.command.LogoutCommand;
import com.edutech.auth.domain.event.TokenRevokedEvent;
import com.edutech.auth.domain.model.RefreshToken;
import com.edutech.auth.domain.port.in.LogoutUseCase;
import com.edutech.auth.domain.port.out.AuditEventPublisher;
import com.edutech.auth.domain.port.out.RefreshTokenRepository;
import com.edutech.auth.domain.port.out.TokenBlacklistPort;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@UseCase
@RequiredArgsConstructor
public class LogoutCommandHandler implements LogoutUseCase {

    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistPort tokenBlacklistPort;
    private final AuditEventPublisher auditEventPublisher;

    @Override
    @Transactional
    public void logout(LogoutCommand command) {
        if (command.refreshToken() != null && !command.refreshToken().isBlank()) {
            String hash = TokenHashUtil.sha256(command.refreshToken());
            refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
                token.revoke();
                refreshTokenRepository.save(token);
            });
        }

        if (command.accessTokenId() != null && !command.accessTokenId().isBlank()) {
            long ttl = 900L;
            tokenBlacklistPort.blacklist(command.accessTokenId(), ttl);
        }

        if (command.userId() != null) {
            auditEventPublisher.publish(new TokenRevokedEvent(
                    UUID.randomUUID(),
                    Instant.now(),
                    command.userId().toString(),
                    1,
                    command.userId(),
                    "LOGOUT"
            ));
        }
    }
}
