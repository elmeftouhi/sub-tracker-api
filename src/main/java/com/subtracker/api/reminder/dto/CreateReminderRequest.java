package com.subtracker.api.reminder.dto;

import com.subtracker.api.reminder.entity.Reminder.NotificationType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO for creating a new reminder.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateReminderRequest {

    @NotNull(message = "Subscription ID is required")
    private UUID subscriptionId;

    @Min(value = 1, message = "Remind days before must be at least 1")
    @Max(value = 30, message = "Remind days before must be at most 30")
    private Integer remindDaysBefore = 3;

    private boolean enabled = true;

    @Size(max = 500, message = "Message must be at most 500 characters")
    private String message;

    private NotificationType notificationType = NotificationType.EMAIL;
}
