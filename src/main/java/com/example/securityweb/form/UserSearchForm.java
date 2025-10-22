package com.example.securityweb.form;

import lombok.Builder;
import lombok.Data;
import org.springframework.web.bind.annotation.RequestParam;

@Data
@Builder
public class UserSearchForm {
    String email;
    String fullName;
    String pageNo;
    String pageSize;
}
