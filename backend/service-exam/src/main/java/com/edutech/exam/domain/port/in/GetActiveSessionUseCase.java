package com.edutech.exam.domain.port.in;

import com.edutech.exam.domain.readmodel.ActiveSessionView;

import java.util.Optional;
import java.util.UUID;

public interface GetActiveSessionUseCase {

    Optional<ActiveSessionView> getActiveSession(UUID studentId, UUID examTemplateId);
}
