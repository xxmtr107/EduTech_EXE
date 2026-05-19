package com.edutech.user.domain.port.in;

import java.util.UUID;

public interface UploadAvatarUseCase {

    String generatePresignedUrl(UUID authUserId, String contentType, String fileName);
}
