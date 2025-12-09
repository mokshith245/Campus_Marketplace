package com.campusmarketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main application class for Campus Marketplace Backend
 * Multi-tenant SaaS platform for university marketplace
 */
@SpringBootApplication
@EnableJpaRepositories
@EnableTransactionManagement
@EnableCaching
public class CampusMarketplaceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusMarketplaceApplication.class, args);
    }
}