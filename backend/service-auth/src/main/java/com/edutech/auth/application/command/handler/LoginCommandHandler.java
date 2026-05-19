package com.edutech.auth.application.command.handler;

import com.edutech.auth.common.exception.ForbiddenException;
import com.edutech.auth.common.exception.UnauthorizedException;
import com.edutech.auth.common.util.TokenHashUtil;
import com.edutech.auth.domain.command.LoginCommand;
import com.edutech.auth.domain.event.LoginFailedEvent;
import com.edutech.auth.domain.event.LoginSucceededEvent;
import com.edutech.auth.domain.model.RefreshToken;
import com.edutech.auth.domain.model.User;
import com.edutech.auth.domain.model.vo.AuthTokens;
import com.edutech.auth.domain.model.vo.Email;
import com.edutech.auth.domain.policy.AccountLockPolicy;
import com.edutech.auth.domain.port.in.LoginUseCase;
import com.edutech.auth.domain.port.out.AccessTokenPort;
import com.edutech.auth.domain.port.out.AuditEventPublisher;
import com.edutech.auth.domain.port.out.FailedLoginAttemptPort;
import com.edutech.auth.domain.port.out.PasswordHasherPort;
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
public class LoginCommandHandler implements LoginUseCase {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final FailedLoginAttemptPort failedLoginAttemptPort;
    private final PasswordHasherPort passwordHasherPort;
    private final AccessTokenPort accessTokenPort;
    private final AuditEventPublisher auditEventPublisher;
    private final AccountLockPolicy accountLockPolicy;

    @Value("${edutech.auth.jwt.refresh-token-ttl-days:7}")
    private int refreshTokenTtlDays;

    @Override
    @Transactional
    public AuthTokens login(LoginCommand command) {
        Email email = Email.of(command.email());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    publishLoginFailed(email.value(), "USER_NOT_FOUND", command.ipAddress());
                    return new UnauthorizedException("Invalid credentials");
                });

        if (user.isLocked()) {
            throw new ForbiddenException("Account is locked");
        }

        if (!passwordHasherPort.matches(command.password(), user.getPasswordHash())) {
            int failedAttempts = failedLoginAttemptPort.incrementAndGet(email);
            if (accountLockPolicy.shouldLock(failedAttempts)) {
                user.lock(failedAttempts);
                userRepository.save(user);
                user.popEvents().forEach(auditEventPublisher::publish);
                throw new ForbiddenException("Account locked due to too many failed login attempts");
            }
            publishLoginFailed(email.value(), "INVALID_PASSWORD", command.ipAddress());
            throw new UnauthorizedException("Invalid credentials");
        }

        failedLoginAttemptPort.clear(email);

        AccessTokenPort.IssuedAccessToken access = accessTokenPort.issue(user, command.deviceId());
        String rawRefresh = UUID.randomUUID().toString();
        String refreshHash = TokenHashUtil.sha256(rawRefresh);
        Instant expiresAt = Instant.now().plus(refreshTokenTtlDays, ChronoUnit.DAYS);

        RefreshToken refreshToken = new RefreshToken(
                UUID.randomUUID(),
                refreshHash,
                user.getUserId(),
                command.deviceId(),
                expiresAt
        );
        refreshTokenRepository.save(refreshToken);

        auditEventPublisher.publish(new LoginSucceededEvent(
                UUID.randomUUID(),
                Instant.now(),
                user.getUserId().value().toString(),
                1,
                user.getEmail().value(),
                command.deviceId(),
                command.ipAddress()
        ));

        return AuthTokens.bearer(access.token(), rawRefresh, access.expiresInSeconds());
    }

    private void publishLoginFailed(String email, String reason, String ipAddress) {
        auditEventPublisher.publish(new LoginFailedEvent(
                UUID.randomUUID(),
                Instant.now(),
                email,
                1,
                email,
                reason,
                ipAddress
        ));
    }
}
