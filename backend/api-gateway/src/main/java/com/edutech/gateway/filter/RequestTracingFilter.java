package com.edutech.gateway.filter;

import com.edutech.shared.observability.TraceContext;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class RequestTracingFilter implements GlobalFilter, Ordered {

    public static final String TRACE_HEADER = "X-Trace-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String incomingTraceId = exchange.getRequest().getHeaders().getFirst(TRACE_HEADER);
        final String traceId = (incomingTraceId == null || incomingTraceId.isBlank())
                ? UUID.randomUUID().toString()
                : incomingTraceId;
        TraceContext.setTraceId(traceId);

        ServerHttpRequest mutated = exchange.getRequest().mutate()
                .header(TRACE_HEADER, traceId)
                .build();
        ServerWebExchange tracedExchange = exchange.mutate().request(mutated).build();

        return chain.filter(tracedExchange)
                .doFinally(signal -> TraceContext.clear())
                .then(Mono.fromRunnable(() -> tracedExchange.getResponse().getHeaders().set(TRACE_HEADER, traceId)));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
