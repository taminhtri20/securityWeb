package com.example.securityweb.security;

import com.example.securityweb.entity.UserPrincipal;
import com.example.securityweb.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthenticationEventsListener {
    private final AuditLogService auditLogService;

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        Object principal = event.getAuthentication().getPrincipal();

        if (principal instanceof UserPrincipal user) {
            auditLogService.log(user, "LOGIN", "User", String.valueOf(user.getUser().getId()), "LOGIN SUCCESS", null);
        }
    }

    @EventListener
    public void onFailure(AbstractAuthenticationFailureEvent event) {
        Object principal = event.getAuthentication().getPrincipal();

        if (principal instanceof UserPrincipal user) {
            auditLogService.log(user, "LOGIN", "User", String.valueOf(user.getUser().getId()), "LOGIN FAILED", null);
        }
    }
}
