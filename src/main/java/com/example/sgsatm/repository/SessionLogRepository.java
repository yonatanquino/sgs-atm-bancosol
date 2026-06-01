package com.example.sgsatm.repository;

import com.example.sgsatm.entity.SessionLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionLogRepository extends JpaRepository<SessionLog, Long> {
}
