package com.edutech.gateway.filter;

import com.edutech.gateway.config.GatewayProperties;
import com.edutech.shared.api.ErrorCodes;
import com.edutech.shared.security.JwtClaims;
import com.edutech.shared.security.JwtVerifier;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USER_ROLES_HEADER = "X-User-Roles";
    public static final String USER_EMAIL_HEADER = "X-User-Email";

    private final JwtVerifier jwtVerifier;
    private final GatewayProperties gatewayProperties;
    private final GatewayResponseWriter responseWriter;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        String traceId = exchange.getRequest().getHeaders().getFirst(RequestTracingFilter.TRACE_HEADER);

        if (gatewayProperties.isPublicPath(path)) {
            return chain.filter(exchange);
        }

        String token = resolveToken(exchange);
        Optional<JwtClaims> claims = jwtVerifier.verify(token);

        if (claims.isEmpty()) {
            return responseWriter.writeError(
                    exchange,
                    HttpStatus.UNAUTHORIZED,
                    ErrorCodes.UNAUTHORIZED,
                    "Authentication required",
                    traceId
            );
        }

        JwtClaims jwt = claims.get();
        com.edutech.shared.observability.TraceContext.setUserId(jwt.userId().toString());

        ServerHttpRequest mutated = exchange.getRequest().mutate()
                .header(USER_ID_HEADER, jwt.userId().toString())
                .header(USER_EMAIL_HEADER, jwt.email() != null ? jwt.email() : "")
                .header(USER_ROLES_HEADER, String.join(",", jwt.roles()))
                .build();

        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private String resolveToken(ServerWebExchange exchange) {
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader;
        }
        String path = exchange.getRequest().getURI().getPath();
        if (path != null && path.startsWith("/ws/")) {
            return exchange.getRequest().getQueryParams().getFirst("token");
        }
        return null;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
