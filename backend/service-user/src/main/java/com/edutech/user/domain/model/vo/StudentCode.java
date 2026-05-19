package com.edutech.user.domain.model.vo;

import java.util.regex.Pattern;

public record StudentCode(String value) {

    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z]{2,10}\\d{6,8}$");

    public StudentCode {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Student code must not be blank");
        }
        String normalized = value.trim().toUpperCase();
        if (!CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid student code format (e.g. SE123456)");
        }
        value = normalized;
    }

    public static StudentCode of(String raw) {
        return new StudentCode(raw);
    }
}
