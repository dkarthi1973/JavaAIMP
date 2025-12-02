package com.aimp.api.controller;

import com.aimp.api.dto.ApiResponse;
import com.aimp.domain.model.User;
import com.aimp.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * REST controller for user management
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Get all users
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        log.info("GET /users - Get all users");
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable Long id) {
        log.info("GET /users/{} - Get user by ID", id);
        try {
            User user = userService.getUserById(id);
            return ResponseEntity.ok(ApiResponse.success(user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("User not found", e.getMessage()));
        }
    }

    /**
     * Create user
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> createUser(
        @RequestBody Map<String, Object> request
    ) {
        log.info("POST /users - Create user");

        try {
            User user = User.builder()
                .username((String) request.get("username"))
                .email((String) request.get("email"))
                .passwordHash((String) request.get("password"))
                .firstName((String) request.get("firstName"))
                .lastName((String) request.get("lastName"))
                .enabled(true)
                .build();

            @SuppressWarnings("unchecked")
            Set<String> roles = request.containsKey("roles")
                ? Set.copyOf((List<String>) request.get("roles"))
                : Set.of("VIEWER");

            User created = userService.createUser(user, roles);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", created));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to create user", e.getMessage()));
        }
    }

    /**
     * Update user
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> updateUser(
        @PathVariable Long id,
        @RequestBody User user
    ) {
        log.info("PUT /users/{} - Update user", id);
        try {
            User updated = userService.updateUser(id, user);
            return ResponseEntity.ok(ApiResponse.success("User updated successfully", updated));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to update user", e.getMessage()));
        }
    }

    /**
     * Assign roles to user
     */
    @PostMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> assignRoles(
        @PathVariable Long id,
        @RequestBody Set<String> roles
    ) {
        log.info("POST /users/{}/roles - Assign roles", id);
        try {
            User user = userService.assignRoles(id, roles);
            return ResponseEntity.ok(ApiResponse.success("Roles assigned successfully", user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to assign roles", e.getMessage()));
        }
    }

    /**
     * Enable/disable user
     */
    @PostMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> toggleStatus(@PathVariable Long id) {
        log.info("POST /users/{}/toggle-status - Toggle user status", id);
        try {
            User user = userService.toggleUserStatus(id);
            return ResponseEntity.ok(ApiResponse.success(
                user.getEnabled() ? "User enabled" : "User disabled", user));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to toggle user status", e.getMessage()));
        }
    }

    /**
     * Delete user
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        log.info("DELETE /users/{} - Delete user", id);
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Failed to delete user", e.getMessage()));
        }
    }
}
