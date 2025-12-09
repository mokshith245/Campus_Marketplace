package com.campusmarketplace.infrastructure.tenant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Tenant interceptor DISABLED - single tenant mode
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.multi-tenant.enabled", havingValue = "true")
public class TenantInterceptor implements HandlerInterceptor {
    // Disabled in single-tenant mode
}
