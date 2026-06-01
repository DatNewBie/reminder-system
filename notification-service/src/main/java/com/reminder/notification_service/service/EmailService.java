package com.reminder.notification_service.service;

import com.reminder.notification_service.client.UserServiceClient;
import com.reminder.notification_service.dto.NotificationMessage;
import com.reminder.notification_service.dto.UserDto;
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
    private final UserServiceClient userServiceClient;

    public void sendNotification(NotificationMessage notification) {
        try {
            UserDto user = userServiceClient.getUserById(notification.getUserId());
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("Reminder: " + notification.getTitle());
            message.setText(buildEmailBody(notification, user));
            
            mailSender.send(message);
            log.info("Email sent successfully to {} for reminder: {}", user.getEmail(), notification.getReminderId());
        } catch (Exception e) {
            log.error("Failed to send email for reminder: {}", notification.getReminderId(), e);
            throw new NotificationSendException("email", notification.getTitle(), e);
        }
    }

    private String buildEmailBody(NotificationMessage notification, UserDto user) {
        String greeting = user.getFullName() != null ? "Hello " + user.getFullName() : "Hello";
        
        return String.format("""
                %s,
                
                This is a reminder notification:
                
                Title: %s
                Message: %s
                Scheduled Time: %s
                
                Best regards,
                Reminder System
                """,
                greeting,
                notification.getTitle(),
                notification.getMessage(),
                notification.getExecutionTime());
    }
}
