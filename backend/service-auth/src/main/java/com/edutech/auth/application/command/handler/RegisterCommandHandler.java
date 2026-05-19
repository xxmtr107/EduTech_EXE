package com.edutech.auth.application.command.handler;

import com.edutech.auth.common.exception.ConflictException;
import com.edutech.auth.common.util.TokenHashUtil;
import com.edutech.auth.domain.command.RegisterCommand;
import com.edutech.auth.domain.event.UserRegisteredEvent;
import com.edutech.auth.domain.model.User;
import com.edutech.auth.domain.model.vo.Email;
import com.edutech.auth.domain.model.vo.UserId;
import com.edutech.auth.domain.policy.PasswordStrengthPolicy;
import com.edutech.auth.domain.port.in.RegisterUseCase;
import com.edutech.auth.domain.port.out.AuditEventPublisher;
import com.edutech.auth.domain.port.out.PasswordHasherPort;
import com.edutech.auth.domain.port.out.UserRepository;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumSet;
import java.util.UUID;

@Service
@UseCase
@RequiredArgsConstructor
public class RegisterCommandHandler implements RegisterUseCase {

    private final UserRepository userRepository;
    private final PasswordHasherPort passwordHasherPort;
    private final AuditEventPublisher auditEventPublisher;
    private final PasswordStrengthPolicy passwordStrengthPolicy = new PasswordStrengthPolicy();

    @Override
    @Transactional
    public UserId register(RegisterCommand command) {
        Email email = Email.of(command.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already registered");
        }

        passwordStrengthPolicy.validate(command.password());
        String hash = passwordHasherPort.hash(command.password());
        UserId userId = UserId.generate();
        User user = new User(
                userId,
                email,
                hash,
                command.fullName(),
                EnumSet.of(command.role())
        );
        userRepository.save(user);

        auditEventPublisher.publish(new UserRegisteredEvent(
                UUID.randomUUID(),
                Instant.now(),
                userId.value().toString(),
                1,
                email.value(),
                command.role().name()
        ));

        return userId;
    }
}
