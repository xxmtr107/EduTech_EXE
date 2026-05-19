package com.edutech.shared.test.fixtures.domain;

import java.util.Set;
import java.util.UUID;

public record User(
        UUID id,
        String email,
        String displayName,
        Set<String> roles
) {
}
