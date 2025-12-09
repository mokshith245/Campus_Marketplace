package com.campusmarketplace.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * Multi-tenant configuration DISABLED
 * Application now uses single database: campus_marketplace
 */
@Configuration
@ConditionalOnProperty(name = "app.multi-tenant.enabled", havingValue = "true")
public class MultiTenantDataSourceConfig {
    // Multi-tenant disabled - Spring Boot auto-configuration handles single datasource
}
