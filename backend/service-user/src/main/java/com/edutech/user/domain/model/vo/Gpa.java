package com.edutech.user.domain.model.vo;

public record Gpa(double value) {

    private static final double MIN = 0.0;
    private static final double MAX = 4.0;

    public Gpa {
        if (value < MIN || value > MAX) {
            throw new IllegalArgumentException("GPA must be between 0.0 and 4.0");
        }
    }

    public static Gpa of(double value) {
        return new Gpa(value);
    }

    public static Gpa zero() {
        return new Gpa(0.0);
    }

    public Gpa addScore(double scoreOnFourPointScale) {
        return new Gpa(Math.min(MAX, (value + scoreOnFourPointScale) / 2.0));
    }
}
