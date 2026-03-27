package com.subtracker.api.tenant.filter;

import com.subtracker.api.tenant.context.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter that extracts tenant information from incoming requests.
 * 
 * The tenant ID is read from the X-Tenant-ID header and stored in TenantContext
 * for use throughout the request lifecycle.
 * 
 * <h2>Usage</h2>
 * <ul>
 *   <li>Clients should send the X-Tenant-ID header with each request</li>
 *   <li>For single-tenant deployments, this header can be omitted</li>
 *   <li>Services can access the tenant ID via TenantContext.getTenantId()</li>
 * </ul>
 * 
 * <h2>Configuration Options</h2>
 * <ul>
 *   <li>TENANT_REQUIRED = true: All requests must have a tenant header (multi-tenant mode)</li>
 *   <li>TENANT_REQUIRED = false: Tenant header is optional (single-tenant or mixed mode)</li>
 * </ul>
 * 
 * <h2>Future Enhancements</h2>
 * <ul>
 *   <li>Extract tenant from JWT token claims instead of header</li>
 *   <li>Resolve tenant from subdomain (tenant1.api.subtracker.com)</li>
 *   <li>Cache tenant configuration for performance</li>
 *   <li>Validate tenant exists and is active</li>
 * </ul>
 * 
 * @see TenantContext
 */
@Slf4j
@Component
@Order(1) // Run early in the filter chain, but after security
public class TenantFilter extends OncePerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant-ID";
    
    /**
     * Set to true to require tenant header on all requests.
     * In single-tenant mode, this should be false.
     */
    private static final boolean TENANT_REQUIRED = false;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        
        try {
            String tenantHeader = request.getHeader(TENANT_HEADER);
            
            if (StringUtils.hasText(tenantHeader)) {
                try {
                    UUID tenantId = UUID.fromString(tenantHeader);
                    TenantContext.setTenantId(tenantId);
                    log.debug("Tenant context set: {}", tenantId);
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid tenant ID format: {}", tenantHeader);
                    if (TENANT_REQUIRED) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, 
                                "Invalid X-Tenant-ID header format. Expected UUID.");
                        return;
                    }
                }
            } else if (TENANT_REQUIRED && !isPublicEndpoint(request)) {
                log.warn("Missing required X-Tenant-ID header");
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, 
                        "X-Tenant-ID header is required");
                return;
            }
            
            filterChain.doFilter(request, response);
            
        } finally {
            // Always clear the tenant context to prevent leaks
            TenantContext.clear();
        }
    }

    /**
     * Check if the request is for a public endpoint that doesn't require tenant context.
     */
    private boolean isPublicEndpoint(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/api/v1/auth/") ||
               path.startsWith("/api-docs") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/actuator");
    }
}
