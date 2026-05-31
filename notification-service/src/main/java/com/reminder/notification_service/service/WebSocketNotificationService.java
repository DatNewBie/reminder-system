package com.reminder.notification_service.service;

import com.reminder.notification_service.dto.NotificationMessage;
import com.reminder.notification_service.dto.WebSocketNotificationPayload;
import com.reminder.notification_service.exception.NotificationSendException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    @Value("${notification.websocket.topic-prefix}")
    private String topicPrefix;

    public void sendNotification(NotificationMessage notification) {
        try {
            WebSocketNotificationPayload payload = WebSocketNotificationPayload.builder()
                    .reminderId(notification.getReminderId())
                    .title(notification.getTitle())
                    .message(notification.getMessage())
                    .timestamp(OffsetDateTime.now())
                    .type("REMINDER")
                    .build();

            String destination = topicPrefix + "/" + notification.getUserId();
            messagingTemplate.convertAndSend(destination, payload);
            
            log.info("WebSocket notification sent successfully for reminder: {} to user: {}", 
                    notification.getReminderId(), 
                    notification.getUserId());
        } catch (Exception e) {
            log.error("Failed to send WebSocket notification for reminder: {}", 
                    notification.getReminderId(), e);
            throw new NotificationSendException("websocket", notification.getTitle(), e);
        }
    }
}
