package com.subtracker.api.subscription.dto;

import com.subtracker.api.subscription.entity.BillingCycle;
import com.subtracker.api.subscription.entity.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for subscription response data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {

    private UUID id;
    private UUID userId;
    private String name;
    private String description;
    private String provider;
    private BigDecimal amount;
    private String currency;
    private BillingCycle billingCycle;
    private Integer customBillingDays;
    private LocalDate startDate;
    private LocalDate nextBillingDate;
    private LocalDate endDate;
    private SubscriptionStatus status;
    private boolean autoRenew;
    private UUID categoryId;
    private String categoryName;
    private String websiteUrl;
    private String logoUrl;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Calculated fields
    private BigDecimal monthlyEquivalent;
    private BigDecimal yearlyEquivalent;
    private Integer daysUntilNextBilling;
}
