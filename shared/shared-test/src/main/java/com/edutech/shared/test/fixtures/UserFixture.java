package com.edutech.shared.test.fixtures;

import com.edutech.shared.test.fixtures.domain.User;

import java.util.Set;
import java.util.UUID;

public final class UserFixture {

    private static final UUID STUDENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID LECTURER_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID ADMIN_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");

    private UserFixture() {
    }

    public static User aStudent() {
        return new User(
                STUDENT_ID,
                "student@fpt.edu.vn",
                "Test Student",
                Set.of("STUDENT")
        );
    }

    public static User aLecturer() {
        return new User(
                LECTURER_ID,
                "lecturer@fpt.edu.vn",
                "Test Lecturer",
                Set.of("LECTURER")
        );
    }

    public static User anAdmin() {
        return new User(
                ADMIN_ID,
                "admin@fpt.edu.vn",
                "Test Admin",
                Set.of("ADMIN", "SUPER_ADMIN")
        );
    }
}
