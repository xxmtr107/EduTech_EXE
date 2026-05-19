package com.edutech.shared.api;

import java.util.List;

public record ErrorResponse(
        String code,
        String message,
        List<ErrorDetail> details,
        String traceId
) {

    public ErrorResponse {
        details = details == null ? List.of() : List.copyOf(details);
    }

    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message, List.of(), null);
    }

    public static ErrorResponse of(String code, String message, List<ErrorDetail> details, String traceId) {
        return new ErrorResponse(code, message, details, traceId);
    }
}
