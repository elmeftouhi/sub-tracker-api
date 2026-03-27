package com.subtracker.api.reminder.entity;

import com.subtracker.api.shared.entity.TenantAwareEntity;
import com.subtracker.api.subscription.entity.Subscription;
import com.subtracker.api.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity representing a reminder for subscription billing.
 */
@Entity
@Table(name = "reminders", indexes = {
        @Index(name = "idx_reminders_user_id", columnList = "user_id"),
        @Index(name = "idx_reminders_subscription_id", columnList = "subscription_id"),
        @Index(name = "idx_reminders_tenant_id", columnList = "tenant_id"),
        @Index(name = "idx_reminders_remind_date", columnList = "remind_date")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Reminder extends TenantAwareEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;

    @Column(name = "remind_days_before", nullable = false)
    @Builder.Default
    private Integer remindDaysBefore = 3;

    @Column(name = "remind_date")
    private LocalDate remindDate;

    @Column(name = "enabled", nullable = false)
    @Builder.Default
    private boolean enabled = true;

    @Column(name = "sent", nullable = false)
    @Builder.Default
    private boolean sent = false;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "message", length = 500)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type")
    @Builder.Default
    private NotificationType notificationType = NotificationType.EMAIL;

    /**
     * Calculate and set the remind date based on subscription's next billing date.
     */
    public void calculateRemindDate() {
        if (subscription != null && subscription.getNextBillingDate() != null) {
            this.remindDate = subscription.getNextBillingDate().minusDays(remindDaysBefore);
        }
    }

    /**
     * Mark the reminder as sent.
     */
    public void markAsSent() {
        this.sent = true;
        this.sentAt = LocalDateTime.now();
    }

    /**
     * Reset the reminder for the next billing cycle.
     */
    public void resetForNextCycle() {
        this.sent = false;
        this.sentAt = null;
        calculateRemindDate();
    }

    /**
     * Check if the reminder is due today.
     */
    public boolean isDueToday() {
        return remindDate != null && remindDate.equals(LocalDate.now());
    }

    /**
     * Check if the reminder is overdue.
     */
    public boolean isOverdue() {
        return remindDate != null && remindDate.isBefore(LocalDate.now()) && !sent;
    }

    /**
     * Notification type enumeration.
     */
    public enum NotificationType {
        EMAIL,
        PUSH,
        SMS
    }
}
