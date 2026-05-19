package com.edutech.user.application.command.handler;

import com.edutech.user.application.command.UploadAvatarCommand;
import com.edutech.user.domain.port.in.UploadAvatarUseCase;
import com.edutech.user.domain.port.out.AuthUserLookupPort;
import com.edutech.user.domain.port.out.FileStoragePort;
import com.edutech.user.common.exception.NotFoundException;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UploadAvatarCommandHandler implements UploadAvatarUseCase {

    private final FileStoragePort fileStoragePort;
    private final AuthUserLookupPort authUserLookupPort;

    @Transactional(readOnly = true)
    public String handle(UploadAvatarCommand command) {
        return generatePresignedUrl(command.authUserId(), command.contentType(), command.fileName());
    }

    @Override
    public String generatePresignedUrl(UUID authUserId, String contentType, String fileName) {
        if (!authUserLookupPort.userExists(authUserId)) {
            throw new NotFoundException("Auth user not found");
        }
        return fileStoragePort.generateAvatarUploadUrl(authUserId, contentType, Duration.ofMinutes(5));
    }
}
