package com.aimp.service;

import com.aimp.domain.model.Role;
import com.aimp.domain.model.User;
import com.aimp.domain.repository.RoleRepository;
import com.aimp.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service for user management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    /**
     * Get all users
     */
    public List<User> getAllUsers() {
        log.debug("Fetching all users");
        return userRepository.findAll();
    }

    /**
     * Get user by ID
     */
    public User getUserById(Long id) {
        log.debug("Fetching user by id: {}", id);
        return userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }

    /**
     * Get user by username
     */
    public User getUserByUsername(String username) {
        log.debug("Fetching user by username: {}", username);
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    /**
     * Create new user
     */
    @Transactional
    public User createUser(User user, Set<String> roleNames) {
        log.info("Creating user: {}", user.getUsername());

        // Check if username exists
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists: " + user.getUsername());
        }

        // Check if email exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists: " + user.getEmail());
        }

        // Encode password
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));

        // Assign roles
        Set<Role> roles = new HashSet<>();
        if (roleNames != null && !roleNames.isEmpty()) {
            for (String roleName : roleNames) {
                Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
                roles.add(role);
            }
        } else {
            // Default role: VIEWER
            Role viewerRole = roleRepository.findByName("VIEWER")
                .orElseThrow(() -> new RuntimeException("Default role VIEWER not found"));
            roles.add(viewerRole);
        }
        user.setRoles(roles);

        User saved = userRepository.save(user);
        auditService.logAction("USER_CREATED", "User", saved.getId().toString(),
            "Created user: " + saved.getUsername());

        return saved;
    }

    /**
     * Update user
     */
    @Transactional
    public User updateUser(Long id, User updatedUser) {
        log.info("Updating user: {}", id);

        User existing = getUserById(id);

        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(existing.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new RuntimeException("Email already exists: " + updatedUser.getEmail());
            }
            existing.setEmail(updatedUser.getEmail());
        }

        if (updatedUser.getFirstName() != null) {
            existing.setFirstName(updatedUser.getFirstName());
        }

        if (updatedUser.getLastName() != null) {
            existing.setLastName(updatedUser.getLastName());
        }

        User saved = userRepository.save(existing);
        auditService.logAction("USER_UPDATED", "User", id.toString(),
            "Updated user: " + existing.getUsername());

        return saved;
    }

    /**
     * Change password
     */
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        log.info("Changing password for user: {}", userId);

        User user = getUserById(userId);

        // Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new RuntimeException("Old password is incorrect");
        }

        // Set new password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        auditService.logAction("PASSWORD_CHANGED", "User", userId.toString(),
            "Password changed for user: " + user.getUsername());
    }

    /**
     * Assign roles to user
     */
    @Transactional
    public User assignRoles(Long userId, Set<String> roleNames) {
        log.info("Assigning roles to user: {}", userId);

        User user = getUserById(userId);

        Set<Role> roles = new HashSet<>();
        for (String roleName : roleNames) {
            Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
            roles.add(role);
        }

        user.setRoles(roles);
        User saved = userRepository.save(user);

        auditService.logAction("ROLES_ASSIGNED", "User", userId.toString(),
            "Assigned roles: " + roleNames + " to user: " + user.getUsername());

        return saved;
    }

    /**
     * Enable/disable user
     */
    @Transactional
    public User toggleUserStatus(Long userId) {
        log.info("Toggling user status: {}", userId);

        User user = getUserById(userId);
        user.setEnabled(!user.getEnabled());

        User saved = userRepository.save(user);
        auditService.logAction("USER_STATUS_CHANGED", "User", userId.toString(),
            "User " + (saved.getEnabled() ? "enabled" : "disabled"));

        return saved;
    }

    /**
     * Delete user
     */
    @Transactional
    public void deleteUser(Long userId) {
        log.info("Deleting user: {}", userId);

        User user = getUserById(userId);
        userRepository.deleteById(userId);

        auditService.logAction("USER_DELETED", "User", userId.toString(),
            "Deleted user: " + user.getUsername());
    }
}
