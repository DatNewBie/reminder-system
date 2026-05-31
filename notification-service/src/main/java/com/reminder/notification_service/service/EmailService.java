package com.reminder.notification_service.service;

import com.reminder.notification_service.dto.NotificationMessage;
import com.reminder.notification_service.exception.NotificationSendException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendNotification(NotificationMessage notification) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("user-" + notification.getUserId() + "@example.com");
            message.setSubject("Reminder: " + notification.getTitle());
            message.setText(buildEmailBody(notification));
            
            mailSender.send(message);
            log.info("Email sent successfully for reminder: {}", notification.getReminderId());
        } catch (Exception e) {
            log.error("Failed to send email for reminder: {}", notification.getReminderId(), e);
            throw new NotificationSendException("email", notification.getTitle(), e);
        }
    }

    private String buildEmailBody(NotificationMessage notification) {
        return String.format("""
                Hello,
                
                This is a reminder notification:
                
                Title: %s
                Message: %s
                Scheduled Time: %s
                
                Best regards,
                Reminder System
                """,
                notification.getTitle(),
                notification.getMessage(),
                notification.getExecutionTime());
    }
}
