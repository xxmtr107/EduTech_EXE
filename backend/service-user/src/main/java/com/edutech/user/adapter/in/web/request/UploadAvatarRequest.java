package com.edutech.user.adapter.in.web.request;

import jakarta.validation.constraints.NotBlank;

public record UploadAvatarRequest(
        @NotBlank String contentType,
        @NotBlank String fileName
) {
}
