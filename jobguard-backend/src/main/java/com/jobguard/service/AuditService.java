package com.jobguard.service;

import com.jobguard.entity.AuditLog;
import com.jobguard.entity.User;
import com.jobguard.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditService {
    private final AuditLogRepository logs;

    public AuditService(AuditLogRepository logs) { this.logs = logs; }

    @Transactional(propagation = Propagation.REQUIRED)
    public void log(User user, String action, String entityType, Long entityId, String details) {
        AuditLog a = new AuditLog();
        a.setUser(user);
        a.setAction(action);
        a.setEntityType(entityType);
        a.setEntityId(entityId);
        a.setDetails(details != null && details.length() > 1000 ? details.substring(0, 1000) : details);
        a.setIpAddress(clientIp());
        logs.save(a);
    }

    private String clientIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest r = attrs.getRequest();
            return r.getRemoteAddr();
        }
        return null;
    }
}
