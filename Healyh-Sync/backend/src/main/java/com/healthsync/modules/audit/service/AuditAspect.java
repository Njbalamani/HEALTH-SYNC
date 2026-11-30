package com.healthsync.modules.audit.service;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditService auditService;

    @Around("@annotation(auditable)")
    public Object record(ProceedingJoinPoint joinPoint, Auditable auditable) throws Throwable {
        try {
            return joinPoint.proceed();
        } finally {
            auditService.log(auditable.action(), auditable.entityType(), extractEntityId(joinPoint.getArgs()), null);
        }
    }

    private String extractEntityId(Object[] args) {
        if (args == null) {
            return null;
        }
        for (Object arg : args) {
            if (arg instanceof UUID uuid) {
                return uuid.toString();
            }
        }
        return null;
    }
}
