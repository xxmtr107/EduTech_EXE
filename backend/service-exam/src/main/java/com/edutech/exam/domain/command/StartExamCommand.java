package com.edutech.exam.domain.command;

import java.util.UUID;

public record StartExamCommand(
        UUID studentId,
        UUID examTemplateId,
        UUID courseId,
        String deviceId,
        String ssid,
        String clientIp
) {
}
