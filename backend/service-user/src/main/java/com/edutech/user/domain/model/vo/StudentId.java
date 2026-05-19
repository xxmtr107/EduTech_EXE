package com.edutech.user.domain.model.vo;

import java.util.UUID;

public record StudentId(UUID value) {

    public StudentId {
        if (value == null) {
            throw new IllegalArgumentException("StudentId must not be null");
        }
    }

    public static StudentId of(UUID value) {
        return new StudentId(value);
    }

    public static StudentId generate() {
        return new StudentId(UUID.randomUUID());
    }
}
