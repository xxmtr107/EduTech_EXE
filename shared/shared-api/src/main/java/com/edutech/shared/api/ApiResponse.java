package com.edutech.shared.api;

import com.edutech.shared.domain.pagination.PageResult;
import com.edutech.shared.observability.TraceContext;

import java.time.Instant;
import java.util.Optional;

public record ApiResponse<T>(
        boolean success,
        T data,
        ErrorResponse error,
        MetaInfo meta,
        String traceId,
        Instant timestamp
) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(
                true,
                data,
                null,
                null,
                TraceContext.getTraceId(),
                Instant.now()
        );
    }

    public static <T> ApiResponse<T> error(ErrorResponse error) {
        String traceId = error.traceId() != null
                ? error.traceId()
                : Optional.ofNullable(TraceContext.getTraceId()).orElse(TraceContext.generateTraceId());
        ErrorResponse enriched = error.traceId() != null
                ? error
                : new ErrorResponse(error.code(), error.message(), error.details(), traceId);
        return new ApiResponse<>(
                false,
                null,
                enriched,
                null,
                traceId,
                Instant.now()
        );
    }

    public static <T> ApiResponse<T> paginated(T data, PageResult<?> page) {
        int size = page.content().isEmpty() ? 0 : page.content().size();
        MetaInfo meta = new MetaInfo(0, size, page.totalElements(), page.totalPages(), page.hasNext());
        return new ApiResponse<>(
                true,
                data,
                null,
                meta,
                TraceContext.getTraceId(),
                Instant.now()
        );
    }

    public static <T> ApiResponse<T> paginated(T data, PageResult<?> page, int pageNumber, int pageSize) {
        MetaInfo meta = new MetaInfo(pageNumber, pageSize, page.totalElements(), page.totalPages(), page.hasNext());
        return new ApiResponse<>(
                true,
                data,
                null,
                meta,
                TraceContext.getTraceId(),
                Instant.now()
        );
    }
}
