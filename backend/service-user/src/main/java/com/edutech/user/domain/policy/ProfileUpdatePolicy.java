package com.edutech.user.domain.policy;

public final class ProfileUpdatePolicy {

    private ProfileUpdatePolicy() {
    }

    public static void validateStudentUpdate(String phone, String avatarUrl) {
        if (phone != null && phone.length() > 20) {
            throw new IllegalArgumentException("Phone must be at most 20 characters");
        }
        if (avatarUrl != null && avatarUrl.length() > 2048) {
            throw new IllegalArgumentException("Avatar URL must be at most 2048 characters");
        }
    }

    public static void validateLecturerUpdate(String bio, String officeHours) {
        if (bio != null && bio.length() > 4000) {
            throw new IllegalArgumentException("Bio must be at most 4000 characters");
        }
        if (officeHours != null && officeHours.length() > 500) {
            throw new IllegalArgumentException("Office hours must be at most 500 characters");
        }
    }
}
