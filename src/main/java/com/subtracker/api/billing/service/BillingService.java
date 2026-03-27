package com.subtracker.api.billing.service;

import com.subtracker.api.billing.dto.BillingSummary;
import com.subtracker.api.subscription.entity.BillingCycle;
import com.subtracker.api.subscription.entity.Subscription;
import com.subtracker.api.subscription.entity.SubscriptionStatus;
import com.subtracker.api.subscription.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for billing-related calculations and analytics.
 * 
 * This is an internal service for tracking billing cycles,
 * calculating costs, and providing analytics.
 * No external payment integration.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BillingService {

    private final SubscriptionRepository subscriptionRepository;

    /**
     * Get a comprehensive billing summary for a user.
     */
    @Transactional(readOnly = true)
    public BillingSummary getBillingSummary(UUID userId) {
        List<Subscription> subscriptions = subscriptionRepository
                .findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE);
        
        if (subscriptions.isEmpty()) {
            return BillingSummary.builder()
                    .totalMonthly(BigDecimal.ZERO)
                    .totalYearly(BigDecimal.ZERO)
                    .averagePerSubscription(BigDecimal.ZERO)
                    .totalSubscriptions(0)
                    .activeSubscriptions(0)
                    .byBillingCycle(Map.of())
                    .byCategory(Map.of())
                    .byCurrency(Map.of())
                    .build();
        }
        
        // Calculate monthly equivalent for each subscription
        BigDecimal totalMonthly = subscriptions.stream()
                .map(this::calculateMonthlyEquivalent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalYearly = totalMonthly.multiply(BigDecimal.valueOf(12));
        
        BigDecimal average = totalMonthly.divide(
                BigDecimal.valueOf(subscriptions.size()), 2, RoundingMode.HALF_UP);
        
        // Group by billing cycle
        Map<String, BigDecimal> byBillingCycle = subscriptions.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getBillingCycle().name(),
                        Collectors.reducing(BigDecimal.ZERO, 
                                this::calculateMonthlyEquivalent, BigDecimal::add)));
        
        // Group by category
        Map<String, BigDecimal> byCategory = subscriptions.stream()
                .filter(s -> s.getCategory() != null)
                .collect(Collectors.groupingBy(
                        s -> s.getCategory().getName(),
                        Collectors.reducing(BigDecimal.ZERO, 
                                this::calculateMonthlyEquivalent, BigDecimal::add)));
        
        // Add uncategorized
        BigDecimal uncategorized = subscriptions.stream()
                .filter(s -> s.getCategory() == null)
                .map(this::calculateMonthlyEquivalent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (uncategorized.compareTo(BigDecimal.ZERO) > 0) {
            byCategory.put("Uncategorized", uncategorized);
        }
        
        // Group by currency (raw amounts, not converted)
        Map<String, BigDecimal> byCurrency = subscriptions.stream()
                .collect(Collectors.groupingBy(
                        Subscription::getCurrency,
                        Collectors.reducing(BigDecimal.ZERO, 
                                Subscription::getAmount, BigDecimal::add)));
        
        long totalCount = subscriptionRepository.countByUserId(userId);
        
        return BillingSummary.builder()
                .totalMonthly(totalMonthly.setScale(2, RoundingMode.HALF_UP))
                .totalYearly(totalYearly.setScale(2, RoundingMode.HALF_UP))
                .averagePerSubscription(average)
                .totalSubscriptions((int) totalCount)
                .activeSubscriptions(subscriptions.size())
                .byBillingCycle(byBillingCycle)
                .byCategory(byCategory)
                .byCurrency(byCurrency)
                .build();
    }

    /**
     * Get subscriptions that need billing date updates.
     */
    @Transactional
    public List<Subscription> updateDueBillingDates() {
        // Find active subscriptions where next billing date has passed
        // This would typically be run as a scheduled job
        
        List<Subscription> updated = new ArrayList<>();
        
        // For now, this is a placeholder for the scheduled job
        // In production, you'd query for subscriptions with nextBillingDate <= today
        
        return updated;
    }

    /**
     * Calculate the next billing dates for a subscription.
     */
    public LocalDate calculateNextBillingDate(Subscription subscription) {
        LocalDate current = subscription.getNextBillingDate();
        if (current == null) {
            current = subscription.getStartDate();
        }
        
        return switch (subscription.getBillingCycle()) {
            case WEEKLY -> current.plusWeeks(1);
            case MONTHLY -> current.plusMonths(1);
            case QUARTERLY -> current.plusMonths(3);
            case YEARLY -> current.plusYears(1);
            case CUSTOM -> {
                Integer days = subscription.getCustomBillingDays();
                yield (days != null && days > 0) ? current.plusDays(days) : current.plusMonths(1);
            }
        };
    }

    /**
     * Calculate monthly equivalent of a subscription.
     */
    public BigDecimal calculateMonthlyEquivalent(Subscription subscription) {
        BigDecimal amount = subscription.getAmount();
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        
        return switch (subscription.getBillingCycle()) {
            case WEEKLY -> amount.multiply(BigDecimal.valueOf(4.33));
            case MONTHLY -> amount;
            case QUARTERLY -> amount.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
            case YEARLY -> amount.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
            case CUSTOM -> {
                Integer days = subscription.getCustomBillingDays();
                if (days != null && days > 0) {
                    yield amount.multiply(BigDecimal.valueOf(30.0 / days));
                }
                yield amount;
            }
        };
    }

    /**
     * Get projected spending for the next N months.
     */
    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getProjectedSpending(UUID userId, int months) {
        List<Subscription> subscriptions = subscriptionRepository
                .findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE);
        
        Map<String, BigDecimal> projections = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        
        for (int i = 0; i < months; i++) {
            LocalDate monthStart = today.plusMonths(i).withDayOfMonth(1);
            String monthKey = monthStart.getMonth().name() + " " + monthStart.getYear();
            
            BigDecimal monthTotal = subscriptions.stream()
                    .map(this::calculateMonthlyEquivalent)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            projections.put(monthKey, monthTotal.setScale(2, RoundingMode.HALF_UP));
        }
        
        return projections;
    }
}
