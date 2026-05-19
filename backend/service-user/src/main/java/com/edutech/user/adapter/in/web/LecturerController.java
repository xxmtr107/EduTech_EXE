package com.edutech.user.adapter.in.web;

import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.security.SecurityContextHelper;
import com.edutech.user.adapter.in.web.request.UpdateLecturerProfileRequest;
import com.edutech.user.application.command.UpdateLecturerProfileCommand;
import com.edutech.user.application.command.handler.UpdateLecturerProfileCommandHandler;
import com.edutech.user.common.exception.UnauthorizedException;
import com.edutech.user.domain.port.in.GetLecturerProfileUseCase;
import com.edutech.user.domain.readmodel.LecturerProfileResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/lecturers")
@RequiredArgsConstructor
@Tag(name = "User Management")
public class LecturerController {

    private final GetLecturerProfileUseCase getLecturerProfileUseCase;
    private final UpdateLecturerProfileCommandHandler updateLecturerProfileCommandHandler;
    private final SecurityContextHelper securityContextHelper;

    @GetMapping("/{id}")
    @Operation(summary = "Get lecturer profile by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Not found")
    })
    public ApiResponse<LecturerProfileResult> getById(@PathVariable UUID id) {
        UUID requesterId = currentUserId();
        return ApiResponse.ok(getLecturerProfileUseCase.getByLecturerId(
                id,
                requesterId,
                isPrivileged()
        ));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current lecturer profile")
    public ApiResponse<LecturerProfileResult> me() {
        return ApiResponse.ok(getLecturerProfileUseCase.getByAuthUserId(currentUserId()));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current lecturer profile (bio, office hours)")
    public ApiResponse<Void> updateMe(@Valid @RequestBody UpdateLecturerProfileRequest request) {
        updateLecturerProfileCommandHandler.handle(new UpdateLecturerProfileCommand(
                currentUserId(),
                request.bio(),
                request.officeHours()
        ));
        return ApiResponse.ok(null);
    }

    private UUID currentUserId() {
        return securityContextHelper.getCurrentUserId()
                .orElseThrow(() -> new UnauthorizedException("Not authenticated"));
    }

    private boolean isPrivileged() {
        return securityContextHelper.hasRole("LECTURER")
                || securityContextHelper.hasRole("ADMIN")
                || securityContextHelper.hasRole("SUPER_ADMIN");
    }
}
