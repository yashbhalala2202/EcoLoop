package com.ecoloop.backend.config;

import com.ecoloop.backend.entity.UserProfile;
import com.ecoloop.backend.repository.UserProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "ADMIN_BOOTSTRAP_ENABLED", havingValue = "true")
public class AdminAccountInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminAccountInitializer.class);

    private final UserProfileRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String fullName;

    public AdminAccountInitializer(
            UserProfileRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_EMAIL:}") String email,
            @Value("${ADMIN_PASSWORD:}") String password,
            @Value("${ADMIN_FULL_NAME:EcoLoop Administrator}") String fullName
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim();
        this.password = password;
        this.fullName = fullName.trim();
    }

    @Override
    public void run(ApplicationArguments arguments) {
        validateConfiguration();

        UserProfile existing = userRepository.findByEmailIgnoreCase(email).orElse(null);
        if (existing != null) {
            if (!"ADMIN".equals(existing.getUserRole())) {
                throw new IllegalStateException(
                        "The configured admin email belongs to a non-admin account. Configure a separate ADMIN_EMAIL."
                );
            }
            LOGGER.info("Configured admin account already exists; no account changes were made.");
            return;
        }

        UserProfile admin = new UserProfile();
        admin.setFullName(fullName);
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setUserRole("ADMIN");
        admin.setAccountStatus("ACTIVE");
        userRepository.saveAndFlush(admin);
        LOGGER.info("Created the configured EcoLoop admin account.");
    }

    private void validateConfiguration() {
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalStateException(
                    "ADMIN_EMAIL and ADMIN_PASSWORD must both be configured when ADMIN_BOOTSTRAP_ENABLED=true."
            );
        }
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalStateException("ADMIN_EMAIL must be a valid email address.");
        }
        if (password.length() < 12 || password.length() > 72
                || !password.matches("(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])[\\x21-\\x7E]+")) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD must be 12-72 printable characters and include lowercase, uppercase, a number, and a symbol."
            );
        }
        if (fullName.isBlank() || fullName.length() > 120) {
            throw new IllegalStateException("ADMIN_FULL_NAME must be between 1 and 120 characters.");
        }
    }
}
