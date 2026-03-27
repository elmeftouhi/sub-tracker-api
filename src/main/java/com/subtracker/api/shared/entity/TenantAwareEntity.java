package com.subtracker.api.shared.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

/**
 * Base class for entities that are tenant-aware.
 * 
 * Extends BaseEntity and adds tenant isolation support.
 * 
 * <h2>Multi-tenancy Evolution Path</h2>
 * 
 * This class is designed to support future multi-tenancy evolution:
 * 
 * <h3>Current Implementation (Shared Database, Shared Schema)</h3>
 * <ul>
 *   <li>All tenants share the same database and schema</li>
 *   <li>Tenant isolation is enforced via the tenantId discriminator column</li>
 *   <li>Queries should always include tenant_id in WHERE clauses</li>
 * </ul>
 * 
 * <h3>Evolution Option 1: Shared Database, Separate Schema</h3>
 * <ul>
 *   <li>Implement Hibernate's MultiTenantConnectionProvider</li>
 *   <li>Use schema-based routing (e.g., tenant_123.subscriptions)</li>
 *   <li>The tenantId field becomes optional or used for cross-tenant queries only</li>
 * </ul>
 * 
 * <h3>Evolution Option 2: Separate Database per Tenant</h3>
 * <ul>
 *   <li>Implement database-per-tenant routing via AbstractRoutingDataSource</li>
 *   <li>Each tenant has complete data isolation</li>
 *   <li>Best for enterprise customers with strict compliance requirements</li>
 * </ul>
 * 
 * @see com.subtracker.api.tenant.context.TenantContext
 * @see com.subtracker.api.tenant.filter.TenantFilter
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@MappedSuperclass
public abstract class TenantAwareEntity extends BaseEntity {

    /**
     * Tenant identifier for data isolation.
     * 
     * In the current implementation, this is used as a discriminator column
     * to filter data by tenant at the application level.
     * 
     * For single-tenant deployments, this can be set to a default value
     * or left null if tenant isolation is not required.
     */
    @Column(name = "tenant_id")
    private UUID tenantId;
}
