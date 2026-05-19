package com.edutech.auth.application.command.handler;

import com.edutech.auth.common.exception.NotFoundException;
import com.edutech.auth.common.exception.UnauthorizedException;
import com.edutech.auth.domain.command.ChangePasswordCommand;
import com.edutech.auth.domain.event.PasswordChangedEvent;
import com.edutech.auth.domain.model.User;
import com.edutech.auth.domain.model.vo.UserId;
import com.edutech.auth.domain.policy.PasswordStrengthPolicy;
import com.edutech.auth.domain.port.in.ChangePasswordUseCase;
import com.edutech.auth.domain.port.out.AuditEventPublisher;
import com.edutech.auth.domain.port.out.PasswordHasherPort;
import com.edutech.auth.domain.port.out.UserRepository;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@UseCase
@RequiredArgsConstructor
public class ChangePasswordCommandHandler implements ChangePasswordUseCase {

    private final UserRepository userRepository;
    private final PasswordHasherPort passwordHasherPort;
    private final AuditEventPublisher auditEventPublisher;
    private final PasswordStrengthPolicy passwordStrengthPolicy = new PasswordStrengthPolicy();

    @Override
    @Transactional
    public void changePassword(ChangePasswordCommand command) {
        User user = userRepository.findById(UserId.of(command.userId()))
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!passwordHasherPort.matches(command.currentPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Current password is incorrect");
        }

        passwordStrengthPolicy.validate(command.newPassword());
        user.changePassword(passwordHasherPort.hash(command.newPassword()));
        userRepository.save(user);

        auditEventPublisher.publish(new PasswordChangedEvent(
                UUID.randomUUID(),
                Instant.now(),
                user.getUserId().value().toString(),
                1,
                user.getEmail().value()
        ));
    }
}
