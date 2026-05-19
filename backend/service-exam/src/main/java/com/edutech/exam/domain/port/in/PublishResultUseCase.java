package com.edutech.exam.domain.port.in;

import java.util.UUID;

public interface PublishResultUseCase {

    void publish(UUID sessionId, UUID lecturerId);
}
