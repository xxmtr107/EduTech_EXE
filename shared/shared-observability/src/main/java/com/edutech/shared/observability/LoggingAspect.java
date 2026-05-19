package com.edutech.shared.observability;

import com.edutech.shared.domain.UseCase;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Around("@within(useCase)")
    public Object logUseCase(ProceedingJoinPoint joinPoint, UseCase useCase) throws Throwable {
        String useCaseName = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String userId = TraceContext.getUserId() != null ? TraceContext.getUserId() : "anonymous";
        String argsSummary = summarizeArgs(joinPoint.getArgs());
        long startedAt = System.currentTimeMillis();

        log.info("UseCase {} started, userId={}, args={}", useCaseName, userId, argsSummary);
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedMs = System.currentTimeMillis() - startedAt;
            log.info("UseCase {} completed in {}ms", useCaseName, elapsedMs);
        }
    }

    private String summarizeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        return Arrays.stream(args)
                .map(arg -> arg == null ? "null" : arg.getClass().getSimpleName())
                .collect(Collectors.joining(", ", "[", "]"));
    }
}
