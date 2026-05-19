package com.edutech.shared.domain.pagination;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageResult<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        boolean hasNext
) {

    public PageResult {
        content = content == null ? List.of() : List.copyOf(content);
    }

    public static <T> PageResult<T> of(List<T> content, long totalElements, int totalPages, boolean hasNext) {
        return new PageResult<>(content, totalElements, totalPages, hasNext);
    }

    public static <T> PageResult<T> from(Page<T> page) {
        return new PageResult<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext()
        );
    }

    public static <T> PageResult<T> empty() {
        return new PageResult<>(List.of(), 0L, 0, false);
    }
}
