package com.edutech.auth.domain.model;

import com.edutech.auth.domain.event.UserLockedEvent;
import com.edutech.auth.domain.model.enums.Role;
import com.edutech.auth.domain.model.enums.UserStatus;
import com.edutech.auth.domain.model.vo.Email;
import com.edutech.auth.domain.model.vo.UserId;
import com.edutech.shared.domain.AggregateRoot;
import lombok.Getter;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Getter
public class User extends AggregateRoot {

    private UserId userId;
    private Email email;
    private String passwordHash;
    private UserStatus status;
    private String fullName;
    private Set<Role> roles = EnumSet.noneOf(Role.class);

    protected User() {
    }

    public User(UserId userId, Email email, String passwordHash, String fullName, Set<Role> roles) {
        this.userId = Objects.requireNonNull(userId);
        this.email = Objects.requireNonNull(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.fullName = fullName;
        this.status = UserStatus.ACTIVE;
        this.roles = EnumSet.copyOf(roles);
        setId(userId.value());
        setCreatedAt(Instant.now());
        setUpdatedAt(Instant.now());
        setVersion(0L);
    }

    public void lock(int failedAttempts) {
        if (this.status == UserStatus.LOCKED) {
            return;
        }
        this.status = UserStatus.LOCKED;
        registerEvent(new UserLockedEvent(
                UUID.randomUUID(),
                Instant.now(),
                userId.value().toString(),
                1,
                email.value(),
                failedAttempts
        ));
    }

    public void unlock() {
        this.status = UserStatus.ACTIVE;
    }

    public void changePassword(String newHash) {
        this.passwordHash = Objects.requireNonNull(newHash);
    }

    public void addRole(Role role) {
        this.roles.add(role);
    }

    public void removeRole(Role role) {
        this.roles.remove(role);
    }

    public boolean isLocked() {
        return status == UserStatus.LOCKED;
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    /** Rehydrates persisted status without emitting domain events. */
    public void rehydrateStatus(UserStatus persistedStatus) {
        this.status = persistedStatus;
    }
}
