package com.reminder.scheduler_service.service;

import com.reminder.scheduler_service.dto.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange}")
    private String exchange;

    @Value("${rabbitmq.email.routing-key}")
    private String emailRoutingKey;

    @Value("${rabbitmq.sms.routing-key}")
    private String smsRoutingKey;

    @Value("${rabbitmq.push.routing-key}")
    private String pushRoutingKey;

    public void publishToAllChannels(NotificationMessage message) {
        publishToEmail(message);
        publishToSms(message);
        publishToPush(message);
    }

    public void publishToEmail(NotificationMessage message) {
        try {
            rabbitTemplate.convertAndSend(exchange, emailRoutingKey, message);
            log.info("Published email notification for reminder: {}", message.getReminderId());
        } catch (Exception e) {
            log.error("Failed to publish email notification for reminder: {}", message.getReminderId(), e);
        }
    }

    public void publishToSms(NotificationMessage message) {
        try {
            rabbitTemplate.convertAndSend(exchange, smsRoutingKey, message);
            log.info("Published SMS notification for reminder: {}", message.getReminderId());
        } catch (Exception e) {
            log.error("Failed to publish SMS notification for reminder: {}", message.getReminderId(), e);
        }
    }

    public void publishToPush(NotificationMessage message) {
        try {
            rabbitTemplate.convertAndSend(exchange, pushRoutingKey, message);
            log.info("Published push notification for reminder: {}", message.getReminderId());
        } catch (Exception e) {
            log.error("Failed to publish push notification for reminder: {}", message.getReminderId(), e);
        }
    }
}
