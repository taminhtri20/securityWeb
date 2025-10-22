package com.example.securityweb.controller;

import com.example.securityweb.entity.AuditLog;
import com.example.securityweb.form.AuditLogSearchForm;
import com.example.securityweb.form.PageData;
import com.example.securityweb.repository.AuditLogRepository;
import com.example.securityweb.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public PageData<AuditLog> getAllLogs(@RequestParam(name = "action", required = false) String action,
                                         @RequestParam(name = "username", required = false) String username,
                                         @RequestParam(name = "pageNo", defaultValue = "0") String pageNo,
                                         @RequestParam(name = "pageSize", defaultValue = "100") String pageSize) {
        AuditLogSearchForm auditLogSearchForm = AuditLogSearchForm.builder()
                .action(action)
                .username(username)
                .pageNo(pageNo)
                .pageSize(pageSize).build();
        return auditLogService.search(auditLogSearchForm);
    }
}
