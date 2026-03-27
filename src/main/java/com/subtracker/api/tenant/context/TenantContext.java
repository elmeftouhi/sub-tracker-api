package com.subtracker.api.tenant.context;

import java.util.UUID;

/**
 * Thread-local context for the current tenant.
 * 
 * This class provides a way to store and retrieve the current tenant ID
 * within the scope of a request. It uses ThreadLocal to ensure tenant isolation
 * across concurrent requests.
 * 
 * <h2>Multi-tenancy Evolution Path</h2>
 * 
 * <h3>Current State: Shared Database with Tenant Discriminator</h3>
 * <ul>
 *   <li>All tenants share the same database and schema</li>
 *   <li>Each tenant-owned entity has a tenant_id column</li>
 *   <li>Application code filters by tenant_id in queries</li>
 *   <li>Simple to implement but requires discipline in query construction</li>
 * </ul>
 * 
 * <h3>Evolution Option 1: Hibernate Filters + Aspects</h3>
 * <ul>
 *   <li>Use Hibernate @Filter annotations on entities</li>
 *   <li>Automatically apply tenant filter to all queries</li>
 *   <li>Create an AOP aspect that enables the filter for each request</li>
 *   <li>Example:
 *     <pre>
 *     @Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
 *     public class Subscription { ... }
 *     </pre>
 *   </li>
 * </ul>
 * 
 * <h3>Evolution Option 2: Separate Schema per Tenant</h3>
 * <ul>
 *   <li>Implement MultiTenantConnectionProvider</li>
 *   <li>Each tenant gets their own database schema</li>
 *   <li>Schema named like: tenant_{tenantId}</li>
 *   <li>Better data isolation, slightly more complex ops</li>
 * </ul>
 * 
 * <h3>Evolution Option 3: Separate Database per Tenant</h3>
 * <ul>
 *   <li>Use AbstractRoutingDataSource to route connections</li>
 *   <li>Each tenant has completely isolated database</li>
 *   <li>Best for enterprise/compliance requirements</li>
 *   <li>Most complex to manage but maximum isolation</li>
 * </ul>
 * 
 * @see com.subtracker.api.tenant.filter.TenantFilter
 */
public final class TenantContext {

    private static final ThreadLocal<UUID> currentTenant = new ThreadLocal<>();

    private TenantContext() {
        // Utility class - prevent instantiation
    }

    /**
     * Set the current tenant ID for this request.
     * 
     * @param tenantId the tenant ID to set
     */
    public static void setTenantId(UUID tenantId) {
        currentTenant.set(tenantId);
    }

    /**
     * Get the current tenant ID.
     * 
     * @return the current tenant ID, or null if not set
     */
    public static UUID getTenantId() {
        return currentTenant.get();
    }

    /**
     * Check if a tenant context is set.
     * 
     * @return true if a tenant ID is set, false otherwise
     */
    public static boolean hasTenant() {
        return currentTenant.get() != null;
    }

    /**
     * Clear the tenant context.
     * Should be called at the end of each request to prevent memory leaks.
     */
    public static void clear() {
        currentTenant.remove();
    }

    /**
     * Require that a tenant context is set.
     * 
     * @return the current tenant ID
     * @throws IllegalStateException if no tenant is set
     */
    public static UUID requireTenantId() {
        UUID tenantId = currentTenant.get();
        if (tenantId == null) {
            throw new IllegalStateException("Tenant context not set. " +
                    "Ensure TenantFilter is configured and X-Tenant-ID header is provided.");
        }
        return tenantId;
    }
}
