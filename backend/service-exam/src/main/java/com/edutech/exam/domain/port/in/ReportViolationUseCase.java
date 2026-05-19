package com.edutech.exam.domain.port.in;

import com.edutech.exam.domain.model.enums.ViolationType;

import java.util.UUID;

public interface ReportViolationUseCase {

    void report(UUID sessionId, UUID studentId, ViolationType type);
}
