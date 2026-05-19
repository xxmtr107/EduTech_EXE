package com.edutech.exam.adapter.in.web.response;

import com.edutech.exam.domain.model.vo.EncryptedContent;

import java.util.Base64;

public record EncryptedContentResponse(
        String ciphertext,
        String iv,
        String tag
) {

    public static EncryptedContentResponse from(EncryptedContent content) {
        return new EncryptedContentResponse(
                Base64.getEncoder().encodeToString(content.ciphertext()),
                Base64.getEncoder().encodeToString(content.iv()),
                Base64.getEncoder().encodeToString(content.tag())
        );
    }
}
