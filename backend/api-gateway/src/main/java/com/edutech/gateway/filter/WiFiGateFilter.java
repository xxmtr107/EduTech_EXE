package com.edutech.gateway.filter;

import com.edutech.gateway.config.GatewayProperties;
import com.edutech.gateway.util.CampusIpMatcher;
import com.edutech.shared.api.ErrorCodes;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class WiFiGateFilter implements GlobalFilter, Ordered {

    private final GatewayProperties gatewayProperties;
    private final GatewayResponseWriter responseWriter;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        if (route == null || !isWifiRequired(route)) {
            return chain.filter(exchange);
        }

        String clientIp = exchange.getRequest().getHeaders().getFirst("X-Client-IP");
        if (clientIp == null || clientIp.isBlank()) {
            clientIp = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
            if (clientIp != null && clientIp.contains(",")) {
                clientIp = clientIp.split(",")[0].trim();
            }
        }
        if (clientIp == null || clientIp.isBlank()) {
            if (exchange.getRequest().getRemoteAddress() != null) {
                clientIp = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
            }
        }

        if (!CampusIpMatcher.isCampusIp(clientIp, gatewayProperties.getCampusIpRanges())) {
            String traceId = exchange.getRequest().getHeaders().getFirst(RequestTracingFilter.TRACE_HEADER);
            return responseWriter.writeError(
                    exchange,
                    HttpStatus.FORBIDDEN,
                    ErrorCodes.WIFI_REQUIRED,
                    "Campus network required for this operation",
                    traceId
            );
        }
        return chain.filter(exchange);
    }

    private boolean isWifiRequired(Route route) {
        Object value = route.getMetadata().get("wifi-required");
        return Boolean.parseBoolean(String.valueOf(value));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 30;
    }
}
