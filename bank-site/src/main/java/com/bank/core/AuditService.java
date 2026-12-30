package com.bank.core;

import com.bank.domain.AuditLog;
import com.bank.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public void log(String actor, String action, String details) {
        String texte = details == null ? "" : details;
        if (texte.length() > 500) {
            texte = texte.substring(0, 500);
        }
        repository.save(new AuditLog(actor, action, texte));
    }
}
