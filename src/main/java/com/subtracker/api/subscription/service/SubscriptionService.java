package com.subtracker.api.subscription.service;

import com.subtracker.api.category.entity.Category;
import com.subtracker.api.category.repository.CategoryRepository;
import com.subtracker.api.shared.dto.PageResponse;
import com.subtracker.api.shared.exception.ResourceNotFoundException;
import com.subtracker.api.subscription.dto.CreateSubscriptionRequest;
import com.subtracker.api.subscription.dto.SubscriptionResponse;
import com.subtracker.api.subscription.dto.UpdateSubscriptionRequest;
import com.subtracker.api.subscription.entity.Subscription;
import com.subtracker.api.subscription.entity.SubscriptionStatus;
import com.subtracker.api.subscription.mapper.SubscriptionMapper;
import com.subtracker.api.subscription.repository.SubscriptionRepository;
import com.subtracker.api.tenant.context.TenantContext;
import com.subtracker.api.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service for subscription management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final CategoryRepository categoryRepository;
    private final SubscriptionMapper subscriptionMapper;

    /**
     * Create a new subscription.
     */
    @Transactional
    public SubscriptionResponse create(CreateSubscriptionRequest request, User user) {
        log.info("Creating subscription '{}' for user {}", request.getName(), user.getId());
        
        Subscription subscription = subscriptionMapper.toEntity(request);
        subscription.setUser(user);
        subscription.setTenantId(TenantContext.getTenantId());
        
        // Set category if provided
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            subscription.setCategory(category);
        }
        
        // Calculate next billing date if not provided
        if (subscription.getNextBillingDate() == null) {
            subscription.setNextBillingDate(subscription.getStartDate());
            subscription.calculateNextBillingDate();
        }
        
        subscription = subscriptionRepository.save(subscription);
        log.info("Subscription created with ID: {}", subscription.getId());
        
        return subscriptionMapper.toResponse(subscription);
    }

    /**
     * Get a subscription by ID.
     */
    @Transactional(readOnly = true)
    public SubscriptionResponse getById(UUID id, UUID userId) {
        Subscription subscription = subscriptionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", id));
        return subscriptionMapper.toResponse(subscription);
    }

    /**
     * Get all subscriptions for a user.
     */
    @Transactional(readOnly = true)
    public PageResponse<SubscriptionResponse> getAllForUser(UUID userId, Pageable pageable) {
        Page<Subscription> page = subscriptionRepository.findByUserId(userId, pageable);
        List<SubscriptionResponse> responses = page.getContent().stream()
                .map(subscriptionMapper::toResponse)
                .toList();
        return PageResponse.from(page, responses);
    }

    /**
     * Get subscriptions by status.
     */
    @Transactional(readOnly = true)
    public PageResponse<SubscriptionResponse> getByStatus(UUID userId, SubscriptionStatus status, Pageable pageable) {
        Page<Subscription> page = subscriptionRepository.findByUserIdAndStatus(userId, status, pageable);
        List<SubscriptionResponse> responses = page.getContent().stream()
                .map(subscriptionMapper::toResponse)
                .toList();
        return PageResponse.from(page, responses);
    }

    /**
     * Search subscriptions by name or provider.
     */
    @Transactional(readOnly = true)
    public PageResponse<SubscriptionResponse> search(UUID userId, String query, Pageable pageable) {
        Page<Subscription> page = subscriptionRepository.searchByNameOrProvider(userId, query, pageable);
        List<SubscriptionResponse> responses = page.getContent().stream()
                .map(subscriptionMapper::toResponse)
                .toList();
        return PageResponse.from(page, responses);
    }

    /**
     * Update a subscription.
     */
    @Transactional
    public SubscriptionResponse update(UUID id, UpdateSubscriptionRequest request, UUID userId) {
        log.info("Updating subscription {} for user {}", id, userId);
        
        Subscription subscription = subscriptionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", id));
        
        // Update fields if provided
        if (request.getName() != null) {
            subscription.setName(request.getName());
        }
        if (request.getDescription() != null) {
            subscription.setDescription(request.getDescription());
        }
        if (request.getProvider() != null) {
            subscription.setProvider(request.getProvider());
        }
        if (request.getAmount() != null) {
            subscription.setAmount(request.getAmount());
        }
        if (request.getCurrency() != null) {
            subscription.setCurrency(request.getCurrency());
        }
        if (request.getBillingCycle() != null) {
            subscription.setBillingCycle(request.getBillingCycle());
        }
        if (request.getCustomBillingDays() != null) {
            subscription.setCustomBillingDays(request.getCustomBillingDays());
        }
        if (request.getStartDate() != null) {
            subscription.setStartDate(request.getStartDate());
        }
        if (request.getNextBillingDate() != null) {
            subscription.setNextBillingDate(request.getNextBillingDate());
        }
        if (request.getEndDate() != null) {
            subscription.setEndDate(request.getEndDate());
        }
        if (request.getStatus() != null) {
            subscription.setStatus(request.getStatus());
        }
        if (request.getAutoRenew() != null) {
            subscription.setAutoRenew(request.getAutoRenew());
        }
        if (request.getWebsiteUrl() != null) {
            subscription.setWebsiteUrl(request.getWebsiteUrl());
        }
        if (request.getLogoUrl() != null) {
            subscription.setLogoUrl(request.getLogoUrl());
        }
        if (request.getNotes() != null) {
            subscription.setNotes(request.getNotes());
        }
        
        // Update category if provided
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            subscription.setCategory(category);
        }
        
        subscription = subscriptionRepository.save(subscription);
        log.info("Subscription {} updated", id);
        
        return subscriptionMapper.toResponse(subscription);
    }

    /**
     * Delete a subscription.
     */
    @Transactional
    public void delete(UUID id, UUID userId) {
        log.info("Deleting subscription {} for user {}", id, userId);
        
        Subscription subscription = subscriptionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", id));
        
        subscriptionRepository.delete(subscription);
        log.info("Subscription {} deleted", id);
    }

    /**
     * Get upcoming billings within the next N days.
     */
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getUpcomingBillings(UUID userId, int days) {
        LocalDate threshold = LocalDate.now().plusDays(days);
        List<Subscription> subscriptions = subscriptionRepository.findUpcomingBillings(userId, threshold);
        return subscriptions.stream()
                .map(subscriptionMapper::toResponse)
                .toList();
    }

    /**
     * Calculate total monthly spending for a user.
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateMonthlyTotal(UUID userId) {
        BigDecimal total = subscriptionRepository.calculateMonthlyTotal(userId);
        return total != null ? total : BigDecimal.ZERO;
    }

    /**
     * Get subscription count by status.
     */
    @Transactional(readOnly = true)
    public long countByStatus(UUID userId, SubscriptionStatus status) {
        return subscriptionRepository.countByUserIdAndStatus(userId, status);
    }

    /**
     * Pause a subscription.
     */
    @Transactional
    public SubscriptionResponse pause(UUID id, UUID userId) {
        Subscription subscription = subscriptionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", id));
        subscription.pause();
        subscription = subscriptionRepository.save(subscription);
        return subscriptionMapper.toResponse(subscription);
    }

    /**
     * Resume a subscription.
     */
    @Transactional
    public SubscriptionResponse resume(UUID id, UUID userId) {
        Subscription subscription = subscriptionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", id));
        subscription.resume();
        subscription = subscriptionRepository.save(subscription);
        return subscriptionMapper.toResponse(subscription);
    }

    /**
     * Cancel a subscription.
     */
    @Transactional
    public SubscriptionResponse cancel(UUID id, UUID userId) {
        Subscription subscription = subscriptionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", id));
        subscription.cancel();
        subscription = subscriptionRepository.save(subscription);
        return subscriptionMapper.toResponse(subscription);
    }
}
