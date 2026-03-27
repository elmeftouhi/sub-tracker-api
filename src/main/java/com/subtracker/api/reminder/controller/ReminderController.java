package com.subtracker.api.reminder.controller;

import com.subtracker.api.reminder.dto.CreateReminderRequest;
import com.subtracker.api.reminder.dto.ReminderResponse;
import com.subtracker.api.reminder.service.ReminderService;
import com.subtracker.api.shared.dto.ApiResponse;
import com.subtracker.api.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for reminder management.
 */
@RestController
@RequestMapping("/api/v1/reminders")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reminders", description = "Reminder management APIs")
public class ReminderController {

    private final ReminderService reminderService;

    /**
     * Create a new reminder.
     */
    @PostMapping
    @Operation(summary = "Create reminder", description = "Create a new reminder for a subscription")
    public ResponseEntity<ApiResponse<ReminderResponse>> create(
            @Valid @RequestBody CreateReminderRequest request,
            @AuthenticationPrincipal User user) {
        ReminderResponse response = reminderService.create(request, user);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Reminder created successfully"));
    }

    /**
     * Get a reminder by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get reminder", description = "Get a reminder by its ID")
    public ResponseEntity<ApiResponse<ReminderResponse>> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        ReminderResponse response = reminderService.getById(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get all reminders for the authenticated user.
     */
    @GetMapping
    @Operation(summary = "List reminders", description = "Get all reminders for the user")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> getAll(@AuthenticationPrincipal User user) {
        List<ReminderResponse> response = reminderService.getAllForUser(user.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get upcoming reminders.
     */
    @GetMapping("/upcoming")
    @Operation(summary = "Upcoming reminders", description = "Get reminders due in the next N days")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> getUpcoming(
            @RequestParam(defaultValue = "7") int days,
            @AuthenticationPrincipal User user) {
        List<ReminderResponse> response = reminderService.getUpcoming(user.getId(), days);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Toggle reminder enabled status.
     */
    @PostMapping("/{id}/toggle")
    @Operation(summary = "Toggle reminder", description = "Toggle reminder enabled/disabled")
    public ResponseEntity<ApiResponse<ReminderResponse>> toggle(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        ReminderResponse response = reminderService.toggleEnabled(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Update remind days.
     */
    @PatchMapping("/{id}/days")
    @Operation(summary = "Update remind days", description = "Update how many days before billing to remind")
    public ResponseEntity<ApiResponse<ReminderResponse>> updateDays(
            @PathVariable UUID id,
            @RequestParam int days,
            @AuthenticationPrincipal User user) {
        ReminderResponse response = reminderService.updateRemindDays(id, days, user.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Delete a reminder.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete reminder", description = "Delete a reminder")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal User user) {
        reminderService.delete(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Reminder deleted successfully"));
    }
}
