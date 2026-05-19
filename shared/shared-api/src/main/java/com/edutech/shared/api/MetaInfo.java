package com.edutech.shared.api;

public record MetaInfo(
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext
) {
}
