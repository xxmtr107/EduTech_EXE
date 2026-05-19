package com.edutech.user.domain.port.in;

import java.util.UUID;

public interface UpdateStudentProfileUseCase {

    void update(UUID authUserId, String phone, String avatarUrl);
}
