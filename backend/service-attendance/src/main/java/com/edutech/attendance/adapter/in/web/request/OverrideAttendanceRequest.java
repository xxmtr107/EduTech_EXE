package com.edutech.attendance.adapter.in.web.request;

import jakarta.validation.constraints.NotBlank;

public record OverrideAttendanceRequest(
        @NotBlank String reason
) {
}
