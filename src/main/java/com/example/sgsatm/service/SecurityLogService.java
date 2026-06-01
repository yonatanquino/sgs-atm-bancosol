package com.example.sgsatm.service;

import com.example.sgsatm.entity.SecurityLog;
import com.example.sgsatm.entity.User;
import com.example.sgsatm.repository.SecurityLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SecurityLogService {
    private final SecurityLogRepository securityLogRepository;

    public SecurityLogService(SecurityLogRepository securityLogRepository) {
        this.securityLogRepository = securityLogRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String eventType, String description, String status, User user, HttpServletRequest request) {
        SecurityLog log = new SecurityLog();
        log.setEventType(eventType);
        log.setDescription(description);
        log.setStatus(status);
        log.setUser(user);
        log.setIpAddress(request != null ? request.getRemoteAddr() : null);
        securityLogRepository.save(log);
    }
}
