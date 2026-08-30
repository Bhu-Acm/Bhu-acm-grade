package com.acmgrade.web.audit;

public interface AuditLogService {

    void record(String action, String module, String targetId, Object beforeData, Object afterData);
}

