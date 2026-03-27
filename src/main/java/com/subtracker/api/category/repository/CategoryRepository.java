package com.subtracker.api.category.repository;

import com.subtracker.api.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Category entity operations.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    /**
     * Find all categories for a user.
     */
    List<Category> findByUserIdOrderByDisplayOrderAsc(UUID userId);

    /**
     * Find a category by ID and user ID.
     */
    Optional<Category> findByIdAndUserId(UUID id, UUID userId);

    /**
     * Check if a category name exists for a user.
     */
    boolean existsByUserIdAndNameIgnoreCase(UUID userId, String name);

    /**
     * Count categories for a user.
     */
    long countByUserId(UUID userId);

    // ==================== Tenant-aware queries ====================

    /**
     * Find all categories for a tenant.
     */
    List<Category> findByTenantIdOrderByDisplayOrderAsc(UUID tenantId);

    /**
     * Find category by ID and tenant ID.
     */
    Optional<Category> findByIdAndTenantId(UUID id, UUID tenantId);
}
