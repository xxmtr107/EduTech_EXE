package com.edutech.shared.api;

public record ErrorDetail(
        String field,
        String code,
        String message
) {
}
