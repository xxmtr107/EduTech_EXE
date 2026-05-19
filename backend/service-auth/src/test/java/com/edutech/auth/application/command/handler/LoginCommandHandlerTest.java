package com.edutech.auth.application.command.handler;

import com.edutech.auth.common.exception.ForbiddenException;
import com.edutech.auth.common.exception.UnauthorizedException;
import com.edutech.auth.domain.command.LoginCommand;
import com.edutech.auth.domain.model.User;
import com.edutech.auth.domain.model.enums.Role;
import com.edutech.auth.domain.model.enums.UserStatus;
import com.edutech.auth.domain.model.vo.AuthTokens;
import com.edutech.auth.domain.model.vo.Email;
import com.edutech.auth.domain.model.vo.UserId;
import com.edutech.auth.domain.policy.AccountLockPolicy;
import com.edutech.auth.domain.port.out.AccessTokenPort;
import com.edutech.auth.domain.port.out.AuditEventPublisher;
import com.edutech.auth.domain.port.out.FailedLoginAttemptPort;
import com.edutech.auth.domain.port.out.PasswordHasherPort;
import com.edutech.auth.domain.port.out.RefreshTokenRepository;
import com.edutech.auth.domain.port.out.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.EnumSet;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginCommandHandlerTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private FailedLoginAttemptPort failedLoginAttemptPort;
    @Mock
    private PasswordHasherPort passwordHasherPort;
    @Mock
    private AccessTokenPort accessTokenPort;
    @Mock
    private AuditEventPublisher auditEventPublisher;
    @Mock
    private AccountLockPolicy accountLockPolicy;

    @InjectMocks
    private LoginCommandHandler handler;

    private User activeUser;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(handler, "refreshTokenTtlDays", 7);
        activeUser = new User(
                UserId.generate(),
                Email.of("student@fpt.edu.vn"),
                "encoded",
                "Student",
                EnumSet.of(Role.STUDENT)
        );
    }

    @Test
    void login_shouldReturnTokensOnSuccess() {
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(activeUser));
        when(passwordHasherPort.matches("Password1!", "encoded")).thenReturn(true);
        when(accessTokenPort.issue(any(), any())).thenReturn(
                new AccessTokenPort.IssuedAccessToken("access", "jti-1", 900)
        );

        AuthTokens tokens = handler.login(new LoginCommand(
                "student@fpt.edu.vn", "Password1!", "device-1", "127.0.0.1", "JUnit"
        ));

        assertThat(tokens.accessToken()).isEqualTo("access");
        verify(failedLoginAttemptPort).clear(any());
        verify(refreshTokenRepository).save(any());
    }

    @Test
    void login_shouldFailWhenUserNotFound() {
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.login(loginCommand()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void login_shouldFailOnWrongPassword() {
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(activeUser));
        when(passwordHasherPort.matches(any(), any())).thenReturn(false);
        when(failedLoginAttemptPort.incrementAndGet(any())).thenReturn(1);
        when(accountLockPolicy.shouldLock(1)).thenReturn(false);

        assertThatThrownBy(() -> handler.login(loginCommand()))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    void login_shouldLockOnFifthFailedAttempt() {
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(activeUser));
        when(passwordHasherPort.matches(any(), any())).thenReturn(false);
        when(failedLoginAttemptPort.incrementAndGet(any())).thenReturn(5);
        when(accountLockPolicy.shouldLock(5)).thenReturn(true);

        assertThatThrownBy(() -> handler.login(loginCommand()))
                .isInstanceOf(ForbiddenException.class);

        verify(userRepository).save(any());
    }

    @Test
    void login_shouldRejectLockedAccount() {
        activeUser.lock(5);
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(activeUser));

        assertThatThrownBy(() -> handler.login(loginCommand()))
                .isInstanceOf(ForbiddenException.class);

        verify(passwordHasherPort, never()).matches(any(), any());
    }

    private LoginCommand loginCommand() {
        return new LoginCommand("student@fpt.edu.vn", "Password1!", "device-1", "127.0.0.1", "JUnit");
    }
}
