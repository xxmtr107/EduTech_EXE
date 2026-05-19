package com.edutech.gateway.web;

import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.api.ErrorCodes;
import com.edutech.shared.api.ErrorResponse;
import com.edutech.shared.observability.TraceContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class GatewayFallbackController {

    @RequestMapping("/fallback")
    public Mono<ResponseEntity<ApiResponse<Void>>> fallback() {
        String traceId = TraceContext.getTraceId() != null
                ? TraceContext.getTraceId()
                : TraceContext.generateTraceId();
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(ApiResponse.error(ErrorResponse.of(
                ErrorCodes.INTERNAL_ERROR,
                "Upstream service is temporarily unavailable. Please try again shortly.",
                null,
                traceId
        ))));
    }
}
