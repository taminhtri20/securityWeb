package com.example.securityweb.form;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuditLogSearchForm {
    private String action;
    private String username;
    private String pageNo;
    private String pageSize;
}
