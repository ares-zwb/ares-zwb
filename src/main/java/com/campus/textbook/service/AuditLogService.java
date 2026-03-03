package com.campus.textbook.service;

import com.campus.textbook.entity.AuditLog;
import com.campus.textbook.entity.User;
import com.campus.textbook.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(User user, String action, String module, String description, HttpServletRequest request) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setAction(action);
        log.setModule(module);
        log.setDescription(description);
        if (request != null) {
            log.setIpAddress(getClientIp(request));
        }
        auditLogRepository.save(log);
    }

    public Page<AuditLog> listAll(Pageable pageable) {
        return auditLogRepository.findAllByOrderByCreateTimeDesc(pageable);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
