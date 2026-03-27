package com.subtracker.api.reminder.mapper;

import com.subtracker.api.reminder.dto.CreateReminderRequest;
import com.subtracker.api.reminder.dto.ReminderResponse;
import com.subtracker.api.reminder.entity.Reminder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for Reminder entity.
 */
@Mapper(componentModel = "spring")
public interface ReminderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "subscription", ignore = true)
    @Mapping(target = "tenantId", ignore = true)
    @Mapping(target = "remindDate", ignore = true)
    @Mapping(target = "sent", constant = "false")
    @Mapping(target = "sentAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Reminder toEntity(CreateReminderRequest request);

    @Mapping(target = "subscriptionId", source = "subscription.id")
    @Mapping(target = "subscriptionName", source = "subscription.name")
    ReminderResponse toResponse(Reminder reminder);
}
