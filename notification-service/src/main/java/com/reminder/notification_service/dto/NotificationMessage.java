package com.reminder.notification_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage {
    private UUID reminderId;
    private UUID userId;
    private String title;
    private String message;
    private OffsetDateTime executionTime;
    private String idempotencyKey;
}
