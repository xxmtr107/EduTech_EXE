package com.edutech.user.domain.model.vo;

import java.util.UUID;

public record LecturerId(UUID value) {

    public LecturerId {
        if (value == null) {
            throw new IllegalArgumentException("LecturerId must not be null");
        }
    }

    public static LecturerId of(UUID value) {
        return new LecturerId(value);
    }

    public static LecturerId generate() {
        return new LecturerId(UUID.randomUUID());
    }
}
