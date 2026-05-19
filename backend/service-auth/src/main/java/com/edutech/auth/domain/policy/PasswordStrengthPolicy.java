package com.edutech.auth.domain.policy;

import java.util.regex.Pattern;

public class PasswordStrengthPolicy {

    private static final Pattern UPPERCASE = Pattern.compile(".*[A-Z].*");
    private static final Pattern DIGIT = Pattern.compile(".*\\d.*");
    private static final Pattern SPECIAL = Pattern.compile(".*[^A-Za-z0-9].*");

    public void validate(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
        if (!UPPERCASE.matcher(password).matches()) {
            throw new IllegalArgumentException("Password must contain at least one uppercase letter");
        }
        if (!DIGIT.matcher(password).matches()) {
            throw new IllegalArgumentException("Password must contain at least one digit");
        }
        if (!SPECIAL.matcher(password).matches()) {
            throw new IllegalArgumentException("Password must contain at least one special character");
        }
    }
}
