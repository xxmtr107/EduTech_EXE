package com.edutech.auth.adapter.in.web;

import com.edutech.auth.adapter.in.web.filter.JwtAuthFilter;
import com.edutech.auth.adapter.in.web.request.LoginRequest;
import com.edutech.auth.adapter.in.web.request.LogoutRequest;
import com.edutech.auth.adapter.in.web.request.RefreshRequest;
import com.edutech.auth.adapter.in.web.request.RegisterRequest;
import com.edutech.auth.application.dto.response.AuthTokensResponse;
import com.edutech.auth.application.dto.response.MeResponse;
import com.edutech.auth.application.dto.response.UserIdResponse;
import com.edutech.auth.common.exception.UnauthorizedException;
import com.edutech.auth.domain.command.LoginCommand;
import com.edutech.auth.domain.command.LogoutCommand;
import com.edutech.auth.domain.command.RefreshCommand;
import com.edutech.auth.domain.command.RegisterCommand;
import com.edutech.auth.domain.port.in.LoginUseCase;
import com.edutech.auth.domain.port.in.LogoutUseCase;
import com.edutech.auth.domain.port.in.RefreshTokenUseCase;
import com.edutech.auth.domain.port.in.RegisterUseCase;
import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.security.JwtClaims;
import com.edutech.shared.security.SecurityContextHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final LoginUseCase loginUseCase;
    private final RegisterUseCase registerUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final SecurityContextHelper securityContextHelper;

    @PostMapping("/login")
    @Operation(summary = "Login with email and password")
    public ApiResponse<AuthTokensResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        var tokens = loginUseCase.login(new LoginCommand(
                request.email(),
                request.password(),
                request.deviceId(),
                httpRequest.getRemoteAddr(),
                httpRequest.getHeader("User-Agent")
        ));
        return ApiResponse.ok(AuthTokensResponse.from(tokens));
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ApiResponse<UserIdResponse> register(@Valid @RequestBody RegisterRequest request) {
        var userId = registerUseCase.register(new RegisterCommand(
                request.email(),
                request.password(),
                request.fullName(),
                request.role()
        ));
        return ApiResponse.ok(new UserIdResponse(userId.value()));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token and issue new access token")
    public ApiResponse<AuthTokensResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        var tokens = refreshTokenUseCase.refresh(new RefreshCommand(
                request.refreshToken(),
                request.deviceId()
        ));
        return ApiResponse.ok(AuthTokensResponse.from(tokens));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout and revoke tokens")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody LogoutRequest request,
            HttpServletRequest httpRequest
    ) {
        String tokenId = (String) httpRequest.getAttribute(JwtAuthFilter.TOKEN_ID_ATTRIBUTE);
        logoutUseCase.logout(new LogoutCommand(
                securityContextHelper.getCurrentUserId().orElse(null),
                request.refreshToken(),
                tokenId
        ));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user from JWT")
    public ApiResponse<MeResponse> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof JwtClaims jwtClaims)) {
            throw new UnauthorizedException("Not authenticated");
        }
        return ApiResponse.ok(new MeResponse(
                jwtClaims.userId(),
                jwtClaims.email(),
                jwtClaims.roles(),
                jwtClaims.permissions(),
                jwtClaims.deviceId()
        ));
    }
}
