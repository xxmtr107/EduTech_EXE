package com.edutech.exam.application.command;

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
