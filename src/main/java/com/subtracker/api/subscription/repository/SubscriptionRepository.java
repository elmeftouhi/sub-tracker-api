package com.subtracker.api.subscription.repository;

import com.subtracker.api.subscription.entity.BillingCycle;
import com.subtracker.api.subscription.entity.Subscription;
import com.subtracker.api.subscription.entity.SubscriptionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Subscription entity operations.
 */
@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, UUID> {

    /**
     * Find all subscriptions for a user.
     */
    Page<Subscription> findByUserId(UUID userId, Pageable pageable);

    /**
     * Find all subscriptions for a user with a specific status.
     */
    Page<Subscription> findByUserIdAndStatus(UUID userId, SubscriptionStatus status, Pageable pageable);

    /**
     * Find a subscription by ID and user ID.
     */
    Optional<Subscription> findByIdAndUserId(UUID id, UUID userId);

    /**
     * Find subscriptions by category for a user.
     */
    Page<Subscription> findByUserIdAndCategoryId(UUID userId, UUID categoryId, Pageable pageable);

    /**
     * Find subscriptions with billing due before a date.
     */
    @Query("SELECT s FROM Subscription s WHERE s.userId = :userId AND s.status = 'ACTIVE' " +
           "AND s.nextBillingDate <= :date ORDER BY s.nextBillingDate ASC")
    List<Subscription> findUpcomingBillings(@Param("userId") UUID userId, @Param("date") LocalDate date);

    /**
     * Find all active subscriptions for a user.
     */
    List<Subscription> findByUserIdAndStatus(UUID userId, SubscriptionStatus status);

    /**
     * Calculate total monthly cost for a user.
     */
    @Query("SELECT SUM(CASE " +
           "WHEN s.billingCycle = 'WEEKLY' THEN s.amount * 4.33 " +
           "WHEN s.billingCycle = 'MONTHLY' THEN s.amount " +
           "WHEN s.billingCycle = 'QUARTERLY' THEN s.amount / 3 " +
           "WHEN s.billingCycle = 'YEARLY' THEN s.amount / 12 " +
           "ELSE s.amount END) FROM Subscription s " +
           "WHERE s.userId = :userId AND s.status = 'ACTIVE'")
    BigDecimal calculateMonthlyTotal(@Param("userId") UUID userId);

    /**
     * Count subscriptions by status for a user.
     */
    long countByUserIdAndStatus(UUID userId, SubscriptionStatus status);

    /**
     * Count all subscriptions for a user.
     */
    long countByUserId(UUID userId);

    /**
     * Search subscriptions by name or provider.
     */
    @Query("SELECT s FROM Subscription s WHERE s.userId = :userId " +
           "AND (LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(s.provider) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Subscription> searchByNameOrProvider(@Param("userId") UUID userId, 
                                               @Param("search") String search, 
                                               Pageable pageable);

    /**
     * Find subscriptions by billing cycle.
     */
    List<Subscription> findByUserIdAndBillingCycle(UUID userId, BillingCycle billingCycle);

    // ==================== Tenant-aware queries ====================

    /**
     * Find all subscriptions for a tenant.
     */
    Page<Subscription> findByTenantId(UUID tenantId, Pageable pageable);

    /**
     * Find subscription by ID and tenant ID.
     */
    Optional<Subscription> findByIdAndTenantId(UUID id, UUID tenantId);
}
