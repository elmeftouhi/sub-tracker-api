package com.subtracker.api.reminder.repository;

import com.subtracker.api.reminder.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Reminder entity operations.
 */
@Repository
public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    /**
     * Find all reminders for a user.
     */
    List<Reminder> findByUserIdOrderByRemindDateAsc(UUID userId);

    /**
     * Find a reminder by ID and user ID.
     */
    Optional<Reminder> findByIdAndUserId(UUID id, UUID userId);

    /**
     * Find reminders for a specific subscription.
     */
    List<Reminder> findBySubscriptionId(UUID subscriptionId);

    /**
     * Find reminders that are due on a specific date.
     */
    @Query("SELECT r FROM Reminder r WHERE r.enabled = true AND r.sent = false AND r.remindDate = :date")
    List<Reminder> findDueReminders(@Param("date") LocalDate date);

    /**
     * Find reminders due between dates.
     */
    @Query("SELECT r FROM Reminder r WHERE r.userId = :userId AND r.enabled = true " +
           "AND r.remindDate BETWEEN :startDate AND :endDate ORDER BY r.remindDate ASC")
    List<Reminder> findUpcomingReminders(@Param("userId") UUID userId, 
                                          @Param("startDate") LocalDate startDate, 
                                          @Param("endDate") LocalDate endDate);

    /**
     * Find unsent reminders for a user.
     */
    List<Reminder> findByUserIdAndEnabledTrueAndSentFalseOrderByRemindDateAsc(UUID userId);

    /**
     * Check if a reminder exists for a subscription.
     */
    boolean existsBySubscriptionIdAndUserId(UUID subscriptionId, UUID userId);

    /**
     * Delete all reminders for a subscription.
     */
    void deleteBySubscriptionId(UUID subscriptionId);

    /**
     * Count active reminders for a user.
     */
    long countByUserIdAndEnabledTrue(UUID userId);

    // ==================== Tenant-aware queries ====================

    /**
     * Find all reminders for a tenant.
     */
    List<Reminder> findByTenantId(UUID tenantId);
}
