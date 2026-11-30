package com.healthsync.modules.audit.service;

import com.healthsync.modules.audit.entity.AuditLog;
import com.healthsync.modules.audit.repository.AuditLogRepository;
import com.healthsync.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final SecurityUtils securityUtils;

    public void log(String action, String entityType, String entityId, String details) {
        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setDetails(details);
        auditLog.setActorEmail(currentEmail());
        HttpServletRequest request = currentRequest();
        if (request != null) {
            auditLog.setIpAddress(request.getRemoteAddr());
            String userAgent = request.getHeader("User-Agent");
            if (userAgent != null && userAgent.length() > 500) {
                userAgent = userAgent.substring(0, 500);
            }
            auditLog.setUserAgent(userAgent);
        }
        auditLogRepository.save(auditLog);
    }

    private String currentEmail() {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            return "system";
        }
        try {
            return securityUtils.currentUser().getEmail();
        } catch (RuntimeException exception) {
            return "system";
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }
}
