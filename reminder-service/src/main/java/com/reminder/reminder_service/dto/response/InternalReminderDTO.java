package com.reminder.reminder_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalReminderDTO {
    private UUID id;
    private UUID userId;
    private String title;
    private String message;
    private String rrule;
    private LocalTime reminderTime;
    private OffsetDateTime nextRunTime;
    private Boolean isActive;
    private String[] channels;
}
