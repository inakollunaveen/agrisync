package com.agrisync.config;

import com.agrisync.entity.Role;
import com.agrisync.entity.User;
import com.agrisync.entity.UserProfile;
import com.agrisync.enums.RoleName;
import com.agrisync.repository.RoleRepository;
import com.agrisync.repository.UserProfileRepository;
import com.agrisync.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final AppProperties appProperties;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminBootstrapRunner(AppProperties appProperties,
                                UserRepository userRepository,
                                RoleRepository roleRepository,
                                UserProfileRepository userProfileRepository,
                                PasswordEncoder passwordEncoder) {
        this.appProperties = appProperties;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String email = appProperties.getAdmin().getBootstrapEmail();
        String password = appProperties.getAdmin().getBootstrapPassword();
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            log.info("Admin bootstrap skipped (ADMIN_BOOTSTRAP_EMAIL/PASSWORD not configured).");
            return;
        }
        String normalized = email.trim().toLowerCase();
        if (password.length() < 8) {
            log.warn("Admin bootstrap skipped: ADMIN_BOOTSTRAP_PASSWORD must be at least 8 characters.");
            return;
        }
        if (userRepository.existsByEmailIgnoreCase(normalized)) {
            log.info("Admin bootstrap account already exists: {}", normalized);
            return;
        }
        Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseThrow(() -> new IllegalStateException("ADMIN role missing from roles table."));
        User admin = new User();
        admin.setEmail(normalized);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(adminRole);
        admin.setActive(true);
        admin.setSuspended(false);
        User saved = userRepository.save(admin);

        UserProfile profile = new UserProfile();
        profile.setUser(saved);
        profile.setFullName("Platform Administrator");
        profile.setPhone("0000000000");
        profile.setOrganizationName("AgriSync Cooperative");
        profile.setPreferredLanguage("en");
        userProfileRepository.save(profile);

        log.info("Provisioned bootstrap ADMIN account: {}", normalized);
    }
}
