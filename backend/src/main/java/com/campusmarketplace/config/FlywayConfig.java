package com.campusmarketplace.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * FlywayConfig DISABLED - single tenant mode, Flyway auto-configured by Spring Boot
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.multi-tenant.enabled", havingValue = "true")
public class FlywayConfig {
    // Disabled in single-tenant mode
}
