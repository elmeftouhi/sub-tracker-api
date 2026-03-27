package com.subtracker.api.tenant.service;

import com.subtracker.api.tenant.context.TenantContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service for tenant-related operations.
 * 
 * Currently provides utility methods for working with tenant context.
 * Can be extended to manage tenant configuration, provisioning, etc.
 * 
 * <h2>Future Enhancements</h2>
 * <ul>
 *   <li>Tenant CRUD operations when Tenant entity is implemented</li>
 *   <li>Tenant provisioning (create schema, seed data, etc.)</li>
 *   <li>Tenant configuration management</li>
 *   <li>Tenant usage/billing tracking</li>
 * </ul>
 */
@Slf4j
@Service
public class TenantService {

    /**
     * Get the current tenant ID from context.
     * Returns null if no tenant is set (single-tenant mode).
     */
    public UUID getCurrentTenantId() {
        return TenantContext.getTenantId();
    }

    /**
     * Get the current tenant ID, throwing if not set.
     * Use this in multi-tenant required operations.
     */
    public UUID requireCurrentTenantId() {
        return TenantContext.requireTenantId();
    }

    /**
     * Check if the application is running in multi-tenant mode.
     * Currently determined by presence of tenant context.
     */
    public boolean isMultiTenantMode() {
        return TenantContext.hasTenant();
    }

    /**
     * Validate that a resource belongs to the current tenant.
     * 
     * @param resourceTenantId the tenant ID of the resource
     * @return true if the resource belongs to the current tenant or no tenant context is set
     */
    public boolean validateTenantAccess(UUID resourceTenantId) {
        UUID currentTenantId = TenantContext.getTenantId();
        
        // If no tenant context, allow access (single-tenant mode)
        if (currentTenantId == null) {
            return true;
        }
        
        // If resource has no tenant (legacy data), allow access
        if (resourceTenantId == null) {
            return true;
        }
        
        return currentTenantId.equals(resourceTenantId);
    }

    /**
     * Assert that a resource belongs to the current tenant.
     * Throws exception if access is denied.
     * 
     * @param resourceTenantId the tenant ID of the resource
     * @throws SecurityException if access is denied
     */
    public void assertTenantAccess(UUID resourceTenantId) {
        if (!validateTenantAccess(resourceTenantId)) {
            log.warn("Tenant access violation. Current: {}, Resource: {}", 
                    TenantContext.getTenantId(), resourceTenantId);
            throw new SecurityException("Access denied: resource belongs to different tenant");
        }
    }
}
