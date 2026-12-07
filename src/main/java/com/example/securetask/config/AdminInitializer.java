package com.example.securetask.config;

import com.example.securetask.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Au démarrage, crée le compte administrateur si ADMIN_USERNAME et
 * ADMIN_PASSWORD sont fournis et que le compte n'existe pas encore.
 */
@Component
@EnableConfigurationProperties(AdminProperties.class)
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);
    private static final int MIN_PASSWORD_LENGTH = 12;

    private final AdminProperties properties;
    private final UserService userService;

    public AdminInitializer(AdminProperties properties, UserService userService) {
        this.properties = properties;
        this.userService = userService;
    }

    @Override
    public void run(ApplicationArguments args) {
        String username = properties.username();
        String password = properties.password();
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            log.info("ADMIN_USERNAME / ADMIN_PASSWORD non définis : aucun administrateur créé");
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            log.warn("ADMIN_PASSWORD trop court (minimum {} caractères) : administrateur non créé", MIN_PASSWORD_LENGTH);
            return;
        }
        userService.createAdminIfMissing(username.trim(), password);
    }
}
