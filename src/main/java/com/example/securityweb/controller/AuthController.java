package com.example.securityweb.controller;

import com.example.securityweb.entity.UserPrincipal;
import com.example.securityweb.form.*;
import com.example.securityweb.security.JwtUtils;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    private final Set<String> blacklistedTokens = Collections.synchronizedSet(new HashSet<>());


    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        String accessToken = jwtUtils.generateAccessToken(authentication);
        String refreshToken = jwtUtils.generateRefreshToken(authentication);

        return ResponseEntity.ok(new JwtResponse(
                accessToken,
                refreshToken,
                userPrincipal.getUsername(),
                userPrincipal.getUser().getEmail()
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshAccessToken(@RequestBody TokenRefreshRequest request) {
        try {
            if (request.getRefreshToken() == null || request.getRefreshToken().isEmpty()) {
                return ResponseEntity.badRequest().body(List.of(Map.of(
                        "code", "E0058",
                        "values", Map.of("0", "JWT String argument cannot be null or empty.")
                )));
            }

            String username = jwtUtils.getUserNameFromJwtToken(request.getRefreshToken());
            String newAccessToken = jwtUtils.generateAccessTokenFromUsername(username);

            return ResponseEntity.ok(new JwtResponse(
                    newAccessToken,
                    request.getRefreshToken(),
                    username,
                    null
            ));

        } catch (ExpiredJwtException e) {
            // 🔹 Token hết hạn
            return ResponseEntity.status(401).body(new MessageForm(MessageCode.E0055, MessageCode.E0055.getCode()));
        } catch (JwtException e) {
            // 🔹 Token sai hoặc không giải mã được
            return ResponseEntity.status(401).body(new MessageForm(MessageCode.E0056, MessageCode.E0056.getCode()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(new MessageForm(MessageCode.E0012, MessageCode.E0012.getCode()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logoutUser(@RequestBody Map<String, String> body) {
        try {
            String token = body.get("token");

            if (token == null || token.isBlank()) {
                return ResponseEntity.badRequest().body(
                        new MessageForm(MessageCode.E0058, "Missing token")
                );
            }

            List<MessageForm> errors = new ArrayList<>();

            // Kiểm tra token có hợp lệ không
            jwtUtils.validateJwtToken(token, errors);
            if (!errors.isEmpty()) {
                return ResponseEntity.status(401).body(
                        new MessageForm(MessageCode.E0056, "Invalid token")
                );
            }

            // ✅ Thêm token vào danh sách blacklist
            blacklistedTokens.add(token);

            return ResponseEntity.ok(Map.of("message", "User logged out successfully!"));

        } catch (JwtException e) {
            return ResponseEntity.status(401).body(
                    new MessageForm(MessageCode.E0056, MessageCode.E0056.getCode())
            );
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(
                    new MessageForm(MessageCode.E0012, MessageCode.E0012.getCode())
            );
        }
    }

    // Phương thức kiểm tra token có bị blacklist không
    public boolean isTokenBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }
}
