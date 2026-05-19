package com.edutech.auth.common.audit;

import com.edutech.auth.adapter.out.persistence.entity.AuditLogJpaEntity;
import com.edutech.auth.adapter.out.persistence.repository.AuditLogJpaRepository;
import com.edutech.shared.domain.UseCase;
import com.edutech.shared.observability.TraceContext;
import com.edutech.shared.security.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogJpaRepository auditLogRepository;
    private final SecurityContextHelper securityContextHelper;

    @Around("@within(useCase)")
    public Object auditUseCase(ProceedingJoinPoint joinPoint, UseCase useCase) throws Throwable {
        String action = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();
        Object result = joinPoint.proceed();

        AuditLogJpaEntity log = new AuditLogJpaEntity();
        log.setId(UUID.randomUUID());
        log.setEntityType("use-case");
        log.setEntityId(action);
        log.setAction(action);
        log.setActorId(securityContextHelper.getCurrentUserId().orElse(null));
        log.setAfterState("\"executed\"");
        log.setIpAddress(TraceContext.getTraceId());
        log.setCreatedAt(Instant.now());
        auditLogRepository.save(log);

        return result;
    }
}
