package com.example.sgsatm.service;

import com.example.sgsatm.entity.SessionLog;
import com.example.sgsatm.entity.User;
import com.example.sgsatm.repository.SessionLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SessionService {
    private final SessionLogRepository sessionLogRepository;

    public SessionService(SessionLogRepository sessionLogRepository) {
        this.sessionLogRepository = sessionLogRepository;
    }

    public SessionLog open(User user) {
        SessionLog sessionLog = new SessionLog();
        sessionLog.setUser(user);
        return sessionLogRepository.save(sessionLog);
    }

    public void close(Long sessionLogId) {
        if (sessionLogId == null) return;
        sessionLogRepository.findById(sessionLogId).ifPresent(log -> {
            log.setEndTime(LocalDateTime.now());
            sessionLogRepository.save(log);
        });
    }
}
