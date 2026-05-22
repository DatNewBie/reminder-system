package com.reminder.scheduler_service.dto;

import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class ReminderDTO {
    private UUID id;
    private UUID userId;
    private String title;
    private String message;
    private String rrule;
    private OffsetDateTime startTime;
    private OffsetDateTime nextRunTime;
    private Boolean isActive;
    private String[] channels;
}
