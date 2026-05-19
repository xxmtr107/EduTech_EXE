package com.edutech.auth.domain.model;

import com.edutech.auth.domain.event.UserLockedEvent;
import com.edutech.auth.domain.model.enums.Role;
import com.edutech.auth.domain.model.enums.UserStatus;
import com.edutech.auth.domain.model.vo.Email;
import com.edutech.auth.domain.model.vo.UserId;
import com.edutech.auth.domain.policy.AccountLockPolicy;
import com.edutech.auth.domain.policy.PasswordStrengthPolicy;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserDomainTest {

    private final AccountLockPolicy lockPolicy = new AccountLockPolicy(5, 900);
    private final PasswordStrengthPolicy passwordPolicy = new PasswordStrengthPolicy();

    @Test
    void accountLockPolicy_shouldLockOnFifthAttempt() {
        assertThat(lockPolicy.shouldLock(4)).isFalse();
        assertThat(lockPolicy.shouldLock(5)).isTrue();
    }

    @Test
    void passwordStrengthPolicy_shouldRejectWeakPassword() {
        assertThatThrownBy(() -> passwordPolicy.validate("short1!"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void passwordStrengthPolicy_shouldAcceptStrongPassword() {
        passwordPolicy.validate("Strong1!pass");
    }

    @Test
    void user_shouldTransitionToLockedAndEmitEvent() {
        User user = new User(
                UserId.generate(),
                Email.of("student@fpt.edu.vn"),
                "hash",
                "Student",
                EnumSet.of(Role.STUDENT)
        );

        user.lock(5);

        assertThat(user.getStatus()).isEqualTo(UserStatus.LOCKED);
        assertThat(user.popEvents()).hasSize(1).first().isInstanceOf(UserLockedEvent.class);
    }

    @Test
    void user_shouldManageRolesAndPassword() {
        User user = new User(
                UserId.generate(),
                Email.of("lecturer@fpt.edu.vn"),
                "old-hash",
                "Lecturer",
                EnumSet.of(Role.STUDENT)
        );

        user.addRole(Role.LECTURER);
        user.changePassword("new-hash");
        user.removeRole(Role.STUDENT);

        assertThat(user.getRoles()).containsExactly(Role.LECTURER);
        assertThat(user.getPasswordHash()).isEqualTo("new-hash");
    }
}
