package com.edutech.auth.adapter.in.web;

import com.edutech.auth.common.exception.NotFoundException;
import com.edutech.auth.domain.model.vo.UserId;
import com.edutech.auth.domain.port.out.UserRepository;
import com.edutech.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth/users")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthUserLookupController {

    private final UserRepository userRepository;

    @GetMapping("/{userId}")
    @Operation(summary = "Lookup auth user by ID (inter-service)")
    public ApiResponse<AuthUserResponse> getUser(@PathVariable UUID userId) {
        var user = userRepository.findById(UserId.of(userId))
                .orElseThrow(() -> new NotFoundException("User not found"));
        return ApiResponse.ok(new AuthUserResponse(
                user.getUserId().value(),
                user.getEmail().value(),
                user.isActive()
        ));
    }

    public record AuthUserResponse(UUID userId, String email, boolean active) {
    }
}
