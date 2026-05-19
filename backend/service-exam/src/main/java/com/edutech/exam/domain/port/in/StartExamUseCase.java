package com.edutech.exam.domain.port.in;

import com.edutech.exam.domain.readmodel.StartExamResult;

import java.util.UUID;

public interface StartExamUseCase {

    StartExamResult start(
            UUID examTemplateId,
            UUID studentId,
            UUID courseId,
            String deviceId,
            String ssid,
            String clientIp
    );
}
