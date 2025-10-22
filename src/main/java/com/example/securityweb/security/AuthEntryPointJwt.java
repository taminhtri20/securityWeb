package com.example.securityweb.security;

import com.example.securityweb.form.MessageCode;
import com.example.securityweb.form.MessageForm;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Component

public class AuthEntryPointJwt implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        Object jwtError = request.getAttribute("jwt_error");
        MessageForm message = null;
        String path = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI).toString();

        if (Objects.nonNull(jwtError)
                && "Missing JWT".equals(((IllegalArgumentException) jwtError).getMessage())
                && !(path.startsWith("/auth/login")
                || path.startsWith("/auth/refresh")
                || path.startsWith("/user/register"))) {

            message = new MessageForm(MessageCode.E0058, "Missing JWT");
        }
        else if (path.startsWith("/auth/login")) {
            message = new MessageForm(MessageCode.E0149, "Invalid username or password");
        }

        if (Objects.nonNull(message)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            new ObjectMapper().writeValue(response.getWriter(), List.of(message));
        }
    }
}
