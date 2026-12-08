package com.campus.grievance.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Initializes email_verified = TRUE for all pre-existing user accounts, demo seed accounts,
 * and institutional accounts (Staff/Admin) on application startup.
 * Newly registered student accounts retain email_verified = FALSE and must verify via OTP.
 */
@Component
public class UserVerificationDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(UserVerificationDataInitializer.class);

    private final JdbcTemplate jdbcTemplate;

    public UserVerificationDataInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            log.info("Checking email verification status for pre-existing accounts...");
            // Safely mark existing accounts as email_verified = TRUE:
            // 1. All STAFF and ADMIN accounts (they never use public registration OTP)
            // 2. All pre-existing demo seed accounts (id <= 19)
            // 3. Pre-existing accounts created before OTP deployment cut-off (created_at < '2026-10-26 00:00:00')
            int updated = jdbcTemplate.update(
                "UPDATE users SET email_verified = TRUE " +
                "WHERE (role IN ('STAFF', 'ADMIN') " +
                "   OR id <= 19 " +
                "   OR created_at < '2026-10-26 00:00:00') " +
                "AND (email_verified IS NULL OR email_verified = FALSE)"
            );
            if (updated > 0) {
                log.info("User verification initialization: {} pre-existing accounts marked as email_verified = TRUE.", updated);
            } else {
                log.info("User verification initialization: All pre-existing accounts are already verified.");
            }
        } catch (Exception e) {
            log.warn("User verification initialization encountered an issue: {}", e.getMessage());
        }
    }
}
