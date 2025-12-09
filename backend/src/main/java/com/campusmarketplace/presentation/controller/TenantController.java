package com.campusmarketplace.presentation.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TenantController DISABLED - single tenant mode (SJSU only)
 */
@Slf4j
@RestController
@RequestMapping("/tenants")
@ConditionalOnProperty(name = "app.multi-tenant.enabled", havingValue = "true")
public class TenantController {
    // Disabled in single-tenant mode
}
