package com.aimp.api.controller;

import com.aimp.api.dto.ApiResponse;
import com.aimp.api.dto.LoginRequest;
import com.aimp.api.dto.LoginResponse;
import com.aimp.domain.model.Role;
import com.aimp.domain.model.User;
import com.aimp.security.JwtUtil;
import com.aimp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST controller for authentication
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    /**
     * Login endpoint
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getUsername(),
                    request.getPassword()
                )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Generate JWT token
            String jwt = jwtUtil.generateToken(authentication.getName(), new HashMap<>());

            // Get user details
            User user = userService.getUserByUsername(request.getUsername());

            // Update last login
            user.setLastLogin(Instant.now());

            // Build response
            LoginResponse loginResponse = LoginResponse.builder()
                .token(jwt)
                .type("Bearer")
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toList()))
                .build();

            log.info("Login successful for user: {}", request.getUsername());
            return ResponseEntity.ok(ApiResponse.success("Login successful", loginResponse));

        } catch (AuthenticationException e) {
            log.error("Login failed for user: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Invalid username or password"));
        }
    }

    /**
     * Get current user info
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        log.info("Fetching current user info for: {}", username);

        try {
            User user = userService.getUserByUsername(username);

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("email", user.getEmail());
            userInfo.put("firstName", user.getFirstName());
            userInfo.put("lastName", user.getLastName());
            userInfo.put("roles", user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList()));
            userInfo.put("enabled", user.getEnabled());
            userInfo.put("lastLogin", user.getLastLogin());

            return ResponseEntity.ok(ApiResponse.success(userInfo));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("User not found"));
        }
    }

    /**
     * Logout endpoint (client-side token removal)
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication != null ? authentication.getName() : "unknown";

        log.info("Logout request from user: {}", username);

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(ApiResponse.success("Logout successful", null));
    }

    /**
     * Validate token
     */
    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> validateToken(
        @RequestHeader("Authorization") String token
    ) {
        try {
            // Remove "Bearer " prefix
            String jwt = token.substring(7);

            boolean isValid = jwtUtil.validateToken(jwt);

            Map<String, Object> result = new HashMap<>();
            result.put("valid", isValid);

            if (isValid) {
                String username = jwtUtil.extractUsername(jwt);
                result.put("username", username);
            }

            return ResponseEntity.ok(ApiResponse.success(result));

        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.success(Map.of("valid", false)));
        }
    }
}
