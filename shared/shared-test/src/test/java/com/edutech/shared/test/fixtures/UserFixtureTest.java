package com.edutech.shared.test.fixtures;

import com.edutech.shared.test.fixtures.domain.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserFixtureTest {

    @Test
    void shouldBuildPredefinedUsers() {
        User student = UserFixture.aStudent();
        User lecturer = UserFixture.aLecturer();
        User admin = UserFixture.anAdmin();

        assertThat(student.roles()).containsExactly("STUDENT");
        assertThat(lecturer.roles()).containsExactly("LECTURER");
        assertThat(admin.roles()).containsExactlyInAnyOrder("ADMIN", "SUPER_ADMIN");
    }
}
