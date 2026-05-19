package com.edutech.exam.application.query.handler;

import com.edutech.exam.application.query.GetActiveSessionQuery;
import com.edutech.exam.domain.port.in.GetActiveSessionUseCase;
import com.edutech.exam.domain.port.out.SessionCachePort;
import com.edutech.exam.domain.readmodel.ActiveSessionView;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetActiveSessionQueryHandler implements GetActiveSessionUseCase {

    private final SessionCachePort sessionCachePort;

    public Optional<ActiveSessionView> handle(GetActiveSessionQuery query) {
        return getActiveSession(query.studentId(), null);
    }

    @Override
    public Optional<ActiveSessionView> getActiveSession(UUID studentId, UUID examTemplateId) {
        return sessionCachePort.findActiveSession(studentId);
    }
}
