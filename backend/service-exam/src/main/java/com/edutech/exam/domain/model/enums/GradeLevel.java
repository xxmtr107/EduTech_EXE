package com.edutech.exam.domain.model.enums;

public enum GradeLevel {
    A,
    B,
    C,
    D,
    F;

    public static GradeLevel fromPercentage(double percentage) {
        if (percentage >= 90.0) {
            return A;
        }
        if (percentage >= 80.0) {
            return B;
        }
        if (percentage >= 70.0) {
            return C;
        }
        if (percentage >= 60.0) {
            return D;
        }
        return F;
    }
}
