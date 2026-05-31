package com.reminder.notification_service.service;

import com.reminder.notification_service.dto.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmsService {

    private final Random random = new Random();

    public void sendNotification(NotificationMessage notification) {
        try {
            simulateSmsSending();
            
            log.info("SMS sent successfully for reminder: {} to user: {}", 
                    notification.getReminderId(), 
                    notification.getUserId());
            log.info("SMS Content - Title: {}, Message: {}", 
                    notification.getTitle(), 
                    notification.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("SMS sending interrupted for reminder: {}", notification.getReminderId(), e);
        }
    }

    private void simulateSmsSending() throws InterruptedException {
        int delay = 100 + random.nextInt(400);
        Thread.sleep(delay);
    }
}
