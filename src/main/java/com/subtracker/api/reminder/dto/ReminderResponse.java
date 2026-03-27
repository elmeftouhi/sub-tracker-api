package com.subtracker.api.reminder.dto;

import com.subtracker.api.reminder.entity.Reminder.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for reminder response data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderResponse {

    private UUID id;
    private UUID subscriptionId;
    private String subscriptionName;
    private Integer remindDaysBefore;
    private LocalDate remindDate;
    private boolean enabled;
    private boolean sent;
    private LocalDateTime sentAt;
    private String message;
    private NotificationType notificationType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
