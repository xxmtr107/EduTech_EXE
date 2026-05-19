package com.edutech.user.adapter.in.web;

import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.security.SecurityContextHelper;
import com.edutech.user.adapter.in.web.request.UploadAvatarRequest;
import com.edutech.user.adapter.in.web.response.PresignedUrlResponse;
import com.edutech.user.application.command.UploadAvatarCommand;
import com.edutech.user.application.command.handler.UploadAvatarCommandHandler;
import com.edutech.user.common.exception.UnauthorizedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management")
public class AvatarController {

    private final UploadAvatarCommandHandler uploadAvatarCommandHandler;
    private final SecurityContextHelper securityContextHelper;

    @PostMapping("/avatar")
    @Operation(summary = "Generate presigned S3 URL for avatar upload")
    public ApiResponse<PresignedUrlResponse> uploadAvatar(@Valid @RequestBody UploadAvatarRequest request) {
        String url = uploadAvatarCommandHandler.handle(new UploadAvatarCommand(
                securityContextHelper.getCurrentUserId()
                        .orElseThrow(() -> new UnauthorizedException("Not authenticated")),
                request.contentType(),
                request.fileName()
        ));
        return ApiResponse.ok(new PresignedUrlResponse(url, 300));
    }
}
