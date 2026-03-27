package com.subtracker.api.billing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO for billing summary statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillingSummary {

    private BigDecimal totalMonthly;
    private BigDecimal totalYearly;
    private BigDecimal averagePerSubscription;
    private int totalSubscriptions;
    private int activeSubscriptions;
    private Map<String, BigDecimal> byBillingCycle;
    private Map<String, BigDecimal> byCategory;
    private Map<String, BigDecimal> byCurrency;
}
