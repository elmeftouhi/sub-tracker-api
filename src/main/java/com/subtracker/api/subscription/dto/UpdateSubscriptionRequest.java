package com.subtracker.api.subscription.dto;

import com.subtracker.api.subscription.entity.BillingCycle;
import com.subtracker.api.subscription.entity.SubscriptionStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for updating an existing subscription.
 * All fields are optional - only provided fields will be updated.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSubscriptionRequest {

    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    @Size(max = 255, message = "Provider must be at most 255 characters")
    private String provider;

    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Invalid amount format")
    private BigDecimal amount;

    @Size(min = 3, max = 3, message = "Currency must be a 3-letter code")
    private String currency;

    private BillingCycle billingCycle;

    @Min(value = 1, message = "Custom billing days must be at least 1")
    private Integer customBillingDays;

    private LocalDate startDate;

    private LocalDate nextBillingDate;

    private LocalDate endDate;

    private SubscriptionStatus status;

    private Boolean autoRenew;

    private UUID categoryId;

    @Size(max = 500, message = "Website URL must be at most 500 characters")
    private String websiteUrl;

    @Size(max = 500, message = "Logo URL must be at most 500 characters")
    private String logoUrl;

    @Size(max = 2000, message = "Notes must be at most 2000 characters")
    private String notes;
}
