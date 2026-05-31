package com.reminder.notification_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebSocketNotificationPayload {
    private UUID reminderId;
    private String title;
    private String message;
    private OffsetDateTime timestamp;
    private String type;
}
