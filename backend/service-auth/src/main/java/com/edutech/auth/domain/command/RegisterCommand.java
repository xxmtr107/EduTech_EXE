package com.edutech.auth.domain.command;

import com.edutech.auth.domain.model.enums.Role;

public record RegisterCommand(
        String email,
        String password,
        String fullName,
        Role role
) {
}
