package com.edutech.user.adapter.in.web.request;

import jakarta.validation.constraints.Size;

public record UpdateStudentProfileRequest(
        @Size(max = 20) String phone,
        @Size(max = 2048) String avatarUrl
) {
}
