package com.example.securityweb.service;

import com.example.securityweb.entity.AuditLog;
import com.example.securityweb.entity.UserPrincipal;
import com.example.securityweb.form.AuditLogSearchForm;
import com.example.securityweb.form.PageData;

public interface AuditLogService {
    PageData<AuditLog> search(AuditLogSearchForm form);

    void log(UserPrincipal userPrincipal, String action, String entityName, String entityId, String description, String ipAddress);
}
