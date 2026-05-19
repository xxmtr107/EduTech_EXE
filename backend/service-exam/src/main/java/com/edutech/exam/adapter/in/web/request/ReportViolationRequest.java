package com.edutech.exam.adapter.in.web.request;

import com.edutech.exam.domain.model.enums.ViolationType;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ReportViolationRequest(
        @NotNull UUID studentId,
        @NotNull ViolationType violationType
) {
}
