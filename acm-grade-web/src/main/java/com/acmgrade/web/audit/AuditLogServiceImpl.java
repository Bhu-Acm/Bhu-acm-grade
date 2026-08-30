package com.acmgrade.web.audit;

import com.acmgrade.infra.persistence.entity.AuditLogEntity;
import com.acmgrade.infra.persistence.repository.AuditLogRepository;
import com.acmgrade.web.auth.UserPrincipal;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Instant;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository, ObjectMapper objectMapper, Clock clock) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    @Override
    public void record(String action, String module, String targetId, Object beforeData, Object afterData) {
        AuditLogEntity entity = new AuditLogEntity();
        entity.setUserId(resolveCurrentUserId());
        entity.setAction(action);
        entity.setModule(module);
        entity.setTargetId(targetId);
        entity.setBeforeData(serialize(beforeData));
        entity.setAfterData(serialize(afterData));
        entity.setIpAddress(MDC.get("clientIp"));
        entity.setCreatedAt(Instant.now(clock));
        auditLogRepository.save(entity);
    }

    private Long resolveCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            try {
                return Long.parseLong(principal.userId());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private String serialize(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String string) {
            return string;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return String.valueOf(value);
        }
    }
}

