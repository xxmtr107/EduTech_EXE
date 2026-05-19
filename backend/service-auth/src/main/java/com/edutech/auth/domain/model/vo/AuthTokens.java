package com.edutech.auth.domain.model.vo;

public record AuthTokens(
        String accessToken,
        String refreshToken,
        long expiresIn,
        String tokenType
) {
    public static AuthTokens bearer(String accessToken, String refreshToken, long expiresIn) {
        return new AuthTokens(accessToken, refreshToken, expiresIn, "Bearer");
    }
}
