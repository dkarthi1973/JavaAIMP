package com.aimp.config;

import com.aimp.domain.model.Role;
import com.aimp.domain.model.User;
import com.aimp.domain.repository.RoleRepository;
import com.aimp.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Initialize default data for the application
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initializeRoles();
        initializeDefaultAdmin();
    }

    private void initializeRoles() {
        if (roleRepository.count() == 0) {
            log.info("Initializing default roles...");

            Role adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            adminRole.setDescription("Administrator with full access");
            adminRole.setPermissions("[\"*\"]"); // All permissions
            roleRepository.save(adminRole);

            Role operatorRole = new Role();
            operatorRole.setName("ROLE_OPERATOR");
            operatorRole.setDescription("Operator who can execute playbooks");
            operatorRole.setPermissions("[\"execute:playbook\",\"view:playbook\",\"view:server\",\"view:execution\"]");
            roleRepository.save(operatorRole);

            Role developerRole = new Role();
            developerRole.setName("ROLE_DEVELOPER");
            developerRole.setDescription("Developer who can create and edit playbooks");
            developerRole.setPermissions("[\"create:playbook\",\"edit:playbook\",\"view:playbook\",\"view:server\",\"view:execution\"]");
            roleRepository.save(developerRole);

            Role viewerRole = new Role();
            viewerRole.setName("ROLE_VIEWER");
            viewerRole.setDescription("Viewer with read-only access");
            viewerRole.setPermissions("[\"view:playbook\",\"view:server\",\"view:execution\",\"view:workflow\"]");
            roleRepository.save(viewerRole);

            log.info("Default roles created successfully");
        }
    }

    private void initializeDefaultAdmin() {
        if (userRepository.findByUsername("admin").isEmpty()) {
            log.info("Creating default admin user...");

            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("Admin role not found"));

            User admin = new User();
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@aimp.com");
            admin.setFirstName("System");
            admin.setLastName("Administrator");
            admin.setEnabled(true);

            Set<Role> roles = new HashSet<>();
            roles.add(adminRole);
            admin.setRoles(roles);

            userRepository.save(admin);

            log.info("Default admin user created successfully");
            log.info("Username: admin");
            log.info("Password: admin123");
            log.info("Please change the default password after first login!");
        }
    }
}
