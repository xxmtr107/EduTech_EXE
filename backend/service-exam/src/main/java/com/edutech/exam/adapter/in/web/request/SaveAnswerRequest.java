package com.edutech.exam.adapter.in.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SaveAnswerRequest(
        @NotNull UUID questionId,
        @NotBlank String answer,
        @NotBlank String idempotencyKey
) {
}
