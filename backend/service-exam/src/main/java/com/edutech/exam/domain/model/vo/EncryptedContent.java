package com.edutech.exam.domain.model.vo;

import java.util.Arrays;
import java.util.Objects;

public record EncryptedContent(byte[] ciphertext, byte[] iv, byte[] tag) {

    public EncryptedContent {
        ciphertext = Objects.requireNonNullElse(ciphertext, new byte[0]).clone();
        iv = Objects.requireNonNullElse(iv, new byte[0]).clone();
        tag = Objects.requireNonNullElse(tag, new byte[0]).clone();
    }

    @Override
    public byte[] ciphertext() {
        return ciphertext.clone();
    }

    @Override
    public byte[] iv() {
        return iv.clone();
    }

    @Override
    public byte[] tag() {
        return tag.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EncryptedContent that)) {
            return false;
        }
        return Arrays.equals(ciphertext, that.ciphertext)
                && Arrays.equals(iv, that.iv)
                && Arrays.equals(tag, that.tag);
    }

    @Override
    public int hashCode() {
        int result = Arrays.hashCode(ciphertext);
        result = 31 * result + Arrays.hashCode(iv);
        result = 31 * result + Arrays.hashCode(tag);
        return result;
    }
}
