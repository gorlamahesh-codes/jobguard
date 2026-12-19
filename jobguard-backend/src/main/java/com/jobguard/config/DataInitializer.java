package com.jobguard.config;

import com.jobguard.entity.User;
import com.jobguard.enums.Role;
import com.jobguard.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin from configuration (never from hard-coded credentials). */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email, password, name;

    public DataInitializer(UserRepository users, PasswordEncoder encoder,
                           @Value("${jobguard.admin.email:}") String email,
                           @Value("${jobguard.admin.password:}") String password,
                           @Value("${jobguard.admin.name:JobGuard Admin}") String name) {
        this.users = users; this.encoder = encoder; this.email = email; this.password = password; this.name = name;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || password.isBlank() || password.startsWith("CHOOSE_A_STRONG")) {
            if (users.countByRole(Role.ADMIN) == 0) {
                log.warn("No admin account exists and jobguard.admin.email/password are not configured. "
                       + "Set them in config/application.properties and restart to create the admin.");
            }
            return;
        }
        String e = email.trim().toLowerCase();
        if (users.existsByEmail(e)) return;
        User admin = new User();
        admin.setEmail(e);
        admin.setFullName(name);
        admin.setRole(Role.ADMIN);
        admin.setPasswordHash(encoder.encode(password));
        users.save(admin);
        log.info("Admin account created for {}", e);
    }
}
