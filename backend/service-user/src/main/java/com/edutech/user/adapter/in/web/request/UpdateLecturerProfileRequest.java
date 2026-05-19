package com.edutech.user.adapter.in.web.request;

import jakarta.validation.constraints.Size;

public record UpdateLecturerProfileRequest(
        @Size(max = 4000) String bio,
        @Size(max = 500) String officeHours
) {
}
