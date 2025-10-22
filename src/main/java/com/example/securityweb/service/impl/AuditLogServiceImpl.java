package com.example.securityweb.service.impl;

import com.example.securityweb.entity.AuditLog;
import com.example.securityweb.entity.UserPrincipal;
import com.example.securityweb.form.AuditLogSearchForm;
import com.example.securityweb.form.PageData;
import com.example.securityweb.repository.AuditLogRepository;
import com.example.securityweb.service.AuditLogService;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {
    private final AuditLogRepository auditLogRepository;

    @Override
    public PageData<AuditLog> search(AuditLogSearchForm form) {
        int pageNo = form.getPageNo() != null ? Integer.parseInt(form.getPageNo()) : 0;
        int pageSize = form.getPageSize() != null ? Integer.parseInt(form.getPageSize()) : 10;

        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(Sort.Direction.DESC, "timestamp"));

        String action = form.getAction() != null ? form.getAction() : "";
        String username = form.getUsername() != null ? form.getUsername() : "";

        Page<AuditLog> page = auditLogRepository.findAllByActionContainingIgnoreCaseAndUsernameContainingIgnoreCaseOrderByTimestampDesc(
                action,
                username,
                pageable
        );

        return new PageData<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                pageNo,
                pageSize
        );
    }

    @Override
    public void log(UserPrincipal userPrincipal, String action, String entityName, String entityId, String description, String ipAddress) {
        AuditLog log = AuditLog.builder()
                .username(userPrincipal.getUsername())
                .action(action)
                .entityName(entityName)
                .entityId(entityId)
                .description(description)
                .timestamp(new Date())
                .ipAddress(ipAddress)
                .build();

        auditLogRepository.save(log);
    }
}
