package com.reminder.notification_service.listener;

import com.rabbitmq.client.Channel;
import com.reminder.notification_service.dto.NotificationMessage;
import com.reminder.notification_service.exception.DuplicateNotificationException;
import com.reminder.notification_service.service.EmailService;
import com.reminder.notification_service.service.IdempotencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationListener {

    private final EmailService emailService;
    private final IdempotencyService idempotencyService;

    @RabbitListener(queues = "${rabbitmq.email.queue}")
    public void handleEmailNotification(NotificationMessage message, 
                                       Channel channel,
                                       @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        log.info("Received email notification request for reminder: {}", message.getReminderId());
        
        try {
            if (!idempotencyService.tryMarkAsProcessed(message.getIdempotencyKey(), "email")) {
                log.info("Email notification already processed for idempotency key: {}", 
                        message.getIdempotencyKey());
                channel.basicAck(deliveryTag, false);
                return;
            }

            emailService.sendNotification(message);
            
            channel.basicAck(deliveryTag, false);
            log.info("Email notification processed successfully for reminder: {}", message.getReminderId());
            
        } catch (Exception e) {
            log.error("Failed to process email notification for reminder: {}", 
                    message.getReminderId(), e);
            try {
                channel.basicNack(deliveryTag, false, false);
            } catch (IOException ioException) {
                log.error("Failed to NACK message", ioException);
            }
        }
    }
}
