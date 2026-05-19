package com.edutech.attendance.domain.port.in;

import java.util.UUID;

public interface ManualOverrideUseCase {

    void overrideToExcused(UUID recordId, String reason, UUID actorId);
}
