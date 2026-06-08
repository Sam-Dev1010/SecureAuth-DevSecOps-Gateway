package com.api.gateway.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.api.gateway.model.AuditLog;
import com.api.gateway.repository.AuditLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void logAction(String username, String action, String url, int statusCode) {
        AuditLog log = new AuditLog(username, action, url, statusCode);
        auditLogRepository.save(log);
    }
}
