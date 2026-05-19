package com.edutech.auth.application.dto.response;

import com.edutech.auth.domain.model.vo.AuthTokens;

public record AuthTokensResponse(
        String accessToken,
        String refreshToken,
        long expiresIn,
        String tokenType
) {
    public static AuthTokensResponse from(AuthTokens tokens) {
        return new AuthTokensResponse(
                tokens.accessToken(),
                tokens.refreshToken(),
                tokens.expiresIn(),
                tokens.tokenType()
        );
    }
}
