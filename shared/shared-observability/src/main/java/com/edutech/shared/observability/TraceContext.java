package com.edutech.shared.observability;

import org.slf4j.MDC;

import java.util.Optional;
import java.util.UUID;

public final class TraceContext {

    public static final String TRACE_ID = "traceId";
    public static final String USER_ID = "userId";
    public static final String REQUEST_ID = "requestId";

    private TraceContext() {
    }

    public static void setTraceId(String traceId) {
        if (traceId != null && !traceId.isBlank()) {
            MDC.put(TRACE_ID, traceId);
        }
    }

    public static void setUserId(String userId) {
        if (userId != null && !userId.isBlank()) {
            MDC.put(USER_ID, userId);
        }
    }

    public static void setRequestId(String requestId) {
        if (requestId != null && !requestId.isBlank()) {
            MDC.put(REQUEST_ID, requestId);
        }
    }

    public static String getTraceId() {
        return Optional.ofNullable(MDC.get(TRACE_ID)).orElse(null);
    }

    public static String getUserId() {
        return Optional.ofNullable(MDC.get(USER_ID)).orElse(null);
    }

    public static String generateTraceId() {
        return UUID.randomUUID().toString();
    }

    public static void clear() {
        MDC.remove(TRACE_ID);
        MDC.remove(USER_ID);
        MDC.remove(REQUEST_ID);
        MDC.clear();
    }
}
