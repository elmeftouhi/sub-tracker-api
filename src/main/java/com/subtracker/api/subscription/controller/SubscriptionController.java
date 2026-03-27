package com.subtracker.api.subscription.controller;

import com.subtracker.api.shared.dto.ApiResponse;
import com.subtracker.api.shared.dto.PageResponse;
import com.subtracker.api.subscription.dto.CreateSubscriptionRequest;
import com.subtracker.api.subscription.dto.SubscriptionResponse;
import com.subtracker.api.subscription.dto.UpdateSubscriptionRequest;
import com.subtracker.api.subscription.entity.SubscriptionStatus;
import com.subtracker.api.subscription.service.SubscriptionService;
import com.subtracker.api.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for subscription management.
 */
@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Subscriptions", description = "Subscription management APIs")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    /**
     * Create a new subscription.
     */
    @PostMapping
    @Operation(summary = "Create subscription", description = "Create a new subscription for the authenticated user")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> create(
            @Valid @RequestBody CreateSubscriptionRequest request,
            @AuthenticationPrincipal User user) {
        SubscriptionResponse response = subscriptionService.create(request, user);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Subscription created successfully"));
    }

    /**
     * Get a subscription by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get subscription", description = "Get a subscription by its ID")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        SubscriptionResponse response = subscriptionService.getById(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get all subscriptions for the authenticated user.
     */
    @GetMapping
    @Operation(summary = "List subscriptions", description = "Get all subscriptions with pagination")
    public ResponseEntity<ApiResponse<PageResponse<SubscriptionResponse>>> getAll(
            @AuthenticationPrincipal User user,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        PageResponse<SubscriptionResponse> response = subscriptionService.getAllForUser(user.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get subscriptions by status.
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "List by status", description = "Get subscriptions filtered by status")
    public ResponseEntity<ApiResponse<PageResponse<SubscriptionResponse>>> getByStatus(
            @PathVariable SubscriptionStatus status,
            @AuthenticationPrincipal User user,
            @PageableDefault(size = 20) Pageable pageable) {
        PageResponse<SubscriptionResponse> response = subscriptionService.getByStatus(user.getId(), status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Search subscriptions.
     */
    @GetMapping("/search")
    @Operation(summary = "Search subscriptions", description = "Search subscriptions by name or provider")
    public ResponseEntity<ApiResponse<PageResponse<SubscriptionResponse>>> search(
            @RequestParam String q,
            @AuthenticationPrincipal User user,
            @PageableDefault(size = 20) Pageable pageable) {
        PageResponse<SubscriptionResponse> response = subscriptionService.search(user.getId(), q, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Update a subscription.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update subscription", description = "Update an existing subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSubscriptionRequest request,
            @AuthenticationPrincipal User user) {
        SubscriptionResponse response = subscriptionService.update(id, request, user.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Subscription updated successfully"));
    }

    /**
     * Delete a subscription.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete subscription", description = "Delete a subscription")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        subscriptionService.delete(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Subscription deleted successfully"));
    }

    /**
     * Get upcoming billings.
     */
    @GetMapping("/upcoming")
    @Operation(summary = "Upcoming billings", description = "Get subscriptions with upcoming billing dates")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getUpcoming(
            @RequestParam(defaultValue = "7") int days,
            @AuthenticationPrincipal User user) {
        List<SubscriptionResponse> response = subscriptionService.getUpcomingBillings(user.getId(), days);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get subscription statistics.
     */
    @GetMapping("/stats")
    @Operation(summary = "Subscription stats", description = "Get subscription statistics for the user")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats(@AuthenticationPrincipal User user) {
        BigDecimal monthlyTotal = subscriptionService.calculateMonthlyTotal(user.getId());
        long activeCount = subscriptionService.countByStatus(user.getId(), SubscriptionStatus.ACTIVE);
        long pausedCount = subscriptionService.countByStatus(user.getId(), SubscriptionStatus.PAUSED);
        long cancelledCount = subscriptionService.countByStatus(user.getId(), SubscriptionStatus.CANCELLED);
        
        Map<String, Object> stats = Map.of(
                "monthlyTotal", monthlyTotal,
                "yearlyTotal", monthlyTotal.multiply(BigDecimal.valueOf(12)),
                "activeCount", activeCount,
                "pausedCount", pausedCount,
                "cancelledCount", cancelledCount,
                "totalCount", activeCount + pausedCount + cancelledCount
        );
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    /**
     * Pause a subscription.
     */
    @PostMapping("/{id}/pause")
    @Operation(summary = "Pause subscription", description = "Pause an active subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> pause(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        SubscriptionResponse response = subscriptionService.pause(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Subscription paused"));
    }

    /**
     * Resume a subscription.
     */
    @PostMapping("/{id}/resume")
    @Operation(summary = "Resume subscription", description = "Resume a paused subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> resume(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        SubscriptionResponse response = subscriptionService.resume(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Subscription resumed"));
    }

    /**
     * Cancel a subscription.
     */
    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel subscription", description = "Cancel a subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> cancel(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        SubscriptionResponse response = subscriptionService.cancel(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Subscription cancelled"));
    }
}
