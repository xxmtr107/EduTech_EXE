package com.edutech.user.domain.port.in;

import java.util.UUID;

public interface UpdateLecturerProfileUseCase {

    void update(UUID authUserId, String bio, String officeHours);
}
