package com.subtracker.api.reminder.service;

import com.subtracker.api.reminder.dto.CreateReminderRequest;
import com.subtracker.api.reminder.dto.ReminderResponse;
import com.subtracker.api.reminder.entity.Reminder;
import com.subtracker.api.reminder.mapper.ReminderMapper;
import com.subtracker.api.reminder.repository.ReminderRepository;
import com.subtracker.api.shared.exception.BadRequestException;
import com.subtracker.api.shared.exception.ResourceNotFoundException;
import com.subtracker.api.subscription.entity.Subscription;
import com.subtracker.api.subscription.repository.SubscriptionRepository;
import com.subtracker.api.tenant.context.TenantContext;
import com.subtracker.api.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service for reminder management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ReminderMapper reminderMapper;

    /**
     * Create a new reminder.
     */
    @Transactional
    public ReminderResponse create(CreateReminderRequest request, User user) {
        log.info("Creating reminder for subscription {} for user {}", request.getSubscriptionId(), user.getId());
        
        // Verify subscription exists and belongs to user
        Subscription subscription = subscriptionRepository.findByIdAndUserId(request.getSubscriptionId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", request.getSubscriptionId()));
        
        // Check if reminder already exists for this subscription
        if (reminderRepository.existsBySubscriptionIdAndUserId(request.getSubscriptionId(), user.getId())) {
            throw new BadRequestException("Reminder already exists for this subscription");
        }
        
        Reminder reminder = reminderMapper.toEntity(request);
        reminder.setUser(user);
        reminder.setSubscription(subscription);
        reminder.setTenantId(TenantContext.getTenantId());
        reminder.calculateRemindDate();
        
        reminder = reminderRepository.save(reminder);
        log.info("Reminder created with ID: {}", reminder.getId());
        
        return reminderMapper.toResponse(reminder);
    }

    /**
     * Get a reminder by ID.
     */
    @Transactional(readOnly = true)
    public ReminderResponse getById(UUID id, UUID userId) {
        Reminder reminder = reminderRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder", "id", id));
        return reminderMapper.toResponse(reminder);
    }

    /**
     * Get all reminders for a user.
     */
    @Transactional(readOnly = true)
    public List<ReminderResponse> getAllForUser(UUID userId) {
        List<Reminder> reminders = reminderRepository.findByUserIdOrderByRemindDateAsc(userId);
        return reminders.stream()
                .map(reminderMapper::toResponse)
                .toList();
    }

    /**
     * Get upcoming reminders.
     */
    @Transactional(readOnly = true)
    public List<ReminderResponse> getUpcoming(UUID userId, int days) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);
        
        List<Reminder> reminders = reminderRepository.findUpcomingReminders(userId, startDate, endDate);
        return reminders.stream()
                .map(reminderMapper::toResponse)
                .toList();
    }

    /**
     * Toggle reminder enabled status.
     */
    @Transactional
    public ReminderResponse toggleEnabled(UUID id, UUID userId) {
        Reminder reminder = reminderRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder", "id", id));
        
        reminder.setEnabled(!reminder.isEnabled());
        reminder = reminderRepository.save(reminder);
        
        return reminderMapper.toResponse(reminder);
    }

    /**
     * Update remind days before.
     */
    @Transactional
    public ReminderResponse updateRemindDays(UUID id, Integer days, UUID userId) {
        Reminder reminder = reminderRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder", "id", id));
        
        if (days < 1 || days > 30) {
            throw new BadRequestException("Remind days must be between 1 and 30");
        }
        
        reminder.setRemindDaysBefore(days);
        reminder.calculateRemindDate();
        reminder = reminderRepository.save(reminder);
        
        return reminderMapper.toResponse(reminder);
    }

    /**
     * Delete a reminder.
     */
    @Transactional
    public void delete(UUID id, UUID userId) {
        log.info("Deleting reminder {} for user {}", id, userId);
        
        Reminder reminder = reminderRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder", "id", id));
        
        reminderRepository.delete(reminder);
        log.info("Reminder {} deleted", id);
    }

    /**
     * Get reminders due today (for notification service).
     */
    @Transactional(readOnly = true)
    public List<Reminder> getDueReminders() {
        return reminderRepository.findDueReminders(LocalDate.now());
    }

    /**
     * Mark a reminder as sent.
     */
    @Transactional
    public void markAsSent(UUID id) {
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reminder", "id", id));
        reminder.markAsSent();
        reminderRepository.save(reminder);
    }
}
