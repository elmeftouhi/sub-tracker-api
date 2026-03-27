package com.subtracker.api.subscription.mapper;

import com.subtracker.api.subscription.dto.CreateSubscriptionRequest;
import com.subtracker.api.subscription.dto.SubscriptionResponse;
import com.subtracker.api.subscription.entity.BillingCycle;
import com.subtracker.api.subscription.entity.Subscription;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * MapStruct mapper for Subscription entity.
 */
@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tenantId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Subscription toEntity(CreateSubscriptionRequest request);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "monthlyEquivalent", expression = "java(calculateMonthlyEquivalent(subscription))")
    @Mapping(target = "yearlyEquivalent", expression = "java(calculateYearlyEquivalent(subscription))")
    @Mapping(target = "daysUntilNextBilling", expression = "java(calculateDaysUntilNextBilling(subscription))")
    SubscriptionResponse toResponse(Subscription subscription);

    /**
     * Calculate monthly equivalent amount based on billing cycle.
     */
    default BigDecimal calculateMonthlyEquivalent(Subscription subscription) {
        if (subscription.getAmount() == null || subscription.getBillingCycle() == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal amount = subscription.getAmount();
        
        return switch (subscription.getBillingCycle()) {
            case WEEKLY -> amount.multiply(BigDecimal.valueOf(4.33)).setScale(2, RoundingMode.HALF_UP);
            case MONTHLY -> amount;
            case QUARTERLY -> amount.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
            case YEARLY -> amount.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
            case CUSTOM -> {
                Integer days = subscription.getCustomBillingDays();
                if (days != null && days > 0) {
                    yield amount.multiply(BigDecimal.valueOf(30.0 / days)).setScale(2, RoundingMode.HALF_UP);
                }
                yield amount;
            }
        };
    }

    /**
     * Calculate yearly equivalent amount based on billing cycle.
     */
    default BigDecimal calculateYearlyEquivalent(Subscription subscription) {
        BigDecimal monthly = calculateMonthlyEquivalent(subscription);
        return monthly.multiply(BigDecimal.valueOf(12)).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate days until next billing.
     */
    default Integer calculateDaysUntilNextBilling(Subscription subscription) {
        if (subscription.getNextBillingDate() == null) {
            return null;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), subscription.getNextBillingDate());
        return (int) days;
    }
}
