package com.subtracker.api.subscription.entity;

import com.subtracker.api.category.entity.Category;
import com.subtracker.api.shared.entity.TenantAwareEntity;
import com.subtracker.api.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity representing a user's subscription to a service or product.
 */
@Entity
@Table(name = "subscriptions", indexes = {
        @Index(name = "idx_subscriptions_user_id", columnList = "user_id"),
        @Index(name = "idx_subscriptions_tenant_id", columnList = "tenant_id"),
        @Index(name = "idx_subscriptions_status", columnList = "status"),
        @Index(name = "idx_subscriptions_next_billing", columnList = "next_billing_date")
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Subscription extends TenantAwareEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "provider", length = 255)
    private String provider;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    @Builder.Default
    private String currency = "USD";

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_cycle", nullable = false)
    private BillingCycle billingCycle;

    @Column(name = "custom_billing_days")
    private Integer customBillingDays;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "next_billing_date")
    private LocalDate nextBillingDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    @Column(name = "auto_renew", nullable = false)
    @Builder.Default
    private boolean autoRenew = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "notes", length = 2000)
    private String notes;

    // ==================== Helper Methods ====================

    /**
     * Check if this subscription is currently active.
     */
    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE;
    }

    /**
     * Check if billing is due within the specified number of days.
     */
    public boolean isBillingDueSoon(int days) {
        if (nextBillingDate == null) {
            return false;
        }
        LocalDate threshold = LocalDate.now().plusDays(days);
        return !nextBillingDate.isAfter(threshold);
    }

    /**
     * Calculate and set the next billing date based on billing cycle.
     */
    public void calculateNextBillingDate() {
        if (nextBillingDate == null) {
            nextBillingDate = startDate;
        }
        
        LocalDate baseDate = nextBillingDate;
        
        switch (billingCycle) {
            case WEEKLY:
                nextBillingDate = baseDate.plusWeeks(1);
                break;
            case MONTHLY:
                nextBillingDate = baseDate.plusMonths(1);
                break;
            case QUARTERLY:
                nextBillingDate = baseDate.plusMonths(3);
                break;
            case YEARLY:
                nextBillingDate = baseDate.plusYears(1);
                break;
            case CUSTOM:
                if (customBillingDays != null && customBillingDays > 0) {
                    nextBillingDate = baseDate.plusDays(customBillingDays);
                }
                break;
        }
    }

    /**
     * Pause the subscription.
     */
    public void pause() {
        this.status = SubscriptionStatus.PAUSED;
    }

    /**
     * Resume a paused subscription.
     */
    public void resume() {
        if (this.status == SubscriptionStatus.PAUSED) {
            this.status = SubscriptionStatus.ACTIVE;
        }
    }

    /**
     * Cancel the subscription.
     */
    public void cancel() {
        this.status = SubscriptionStatus.CANCELLED;
        this.autoRenew = false;
    }
}
