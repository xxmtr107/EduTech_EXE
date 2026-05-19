package com.edutech.user.adapter.in.web.response;

public record PresignedUrlResponse(String uploadUrl, int expiresInSeconds) {
}
