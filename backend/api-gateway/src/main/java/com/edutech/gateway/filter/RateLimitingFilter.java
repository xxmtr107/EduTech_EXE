package com.edutech.gateway.filter;

import com.edutech.gateway.config.GatewayProperties;
import com.edutech.shared.api.ErrorCodes;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RateLimitingFilter implements GlobalFilter, Ordered {

    private static final String KEY_PREFIX = "gateway:ratelimit:";

    private final ReactiveStringRedisTemplate redisTemplate;
    private final GatewayProperties gatewayProperties;
    private final GatewayResponseWriter responseWriter;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (path != null && (path.startsWith("/actuator") || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs") || path.equals("/fallback"))) {
            return chain.filter(exchange);
        }

        int limit = path != null && path.startsWith("/api/v1/ai/")
                ? gatewayProperties.getAiRateLimitPerMinute()
                : gatewayProperties.getDefaultRateLimitPerMinute();

        String bucketKey = resolveBucketKey(exchange);
        String redisKey = KEY_PREFIX + bucketKey + ":" + (path != null && path.startsWith("/api/v1/ai/") ? "ai" : "default");
        String traceId = exchange.getRequest().getHeaders().getFirst(RequestTracingFilter.TRACE_HEADER);

        return redisTemplate.opsForValue().increment(redisKey)
                .flatMap(count -> {
                    if (count != null && count == 1L) {
                        return redisTemplate.expire(redisKey, Duration.ofMinutes(1)).thenReturn(count);
                    }
                    return Mono.just(count);
                })
                .flatMap(count -> {
                    if (count != null && count > limit) {
                        exchange.getResponse().getHeaders().set("Retry-After", "60");
                        return responseWriter.writeError(
                                exchange,
                                HttpStatus.TOO_MANY_REQUESTS,
                                ErrorCodes.FORBIDDEN,
                                "Rate limit exceeded",
                                traceId
                        );
                    }
                    return chain.filter(exchange);
                });
    }

    private String resolveBucketKey(ServerWebExchange exchange) {
        String userId = exchange.getRequest().getHeaders().getFirst(JwtAuthenticationFilter.USER_ID_HEADER);
        if (userId != null && !userId.isBlank()) {
            return "user:" + userId;
        }
        String forwarded = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return "ip:" + forwarded.split(",")[0].trim();
        }
        String remote = exchange.getRequest().getRemoteAddress() != null
                ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                : "unknown";
        return "ip:" + remote;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }
}
