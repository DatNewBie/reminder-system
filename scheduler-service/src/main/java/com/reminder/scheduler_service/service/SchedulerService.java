package com.reminder.scheduler_service.service;

import com.reminder.scheduler_service.dto.NotificationMessage;
import com.reminder.scheduler_service.dto.ReminderDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {

    private final ReminderServiceClient reminderServiceClient;
    private final ExecutionLogService executionLogService;
    private final NotificationPublisher notificationPublisher;
    private final RRuleCalculator rruleCalculator;

    public void processReminders() {
        OffsetDateTime now = OffsetDateTime.now();
        log.info("Starting reminder processing at {}", now);

        List<ReminderDTO> dueReminders = reminderServiceClient.getDueReminders(now);
        log.info("Found {} due reminders", dueReminders.size());

        for (ReminderDTO reminder : dueReminders) {
            try {
                processReminder(reminder, now);
            } catch (Exception e) {
                log.error("Failed to process reminder: {}", reminder.getId(), e);
                executionLogService.logFailure(reminder.getId(), now, e.getMessage());
            }
        }

        log.info("Completed reminder processing");
    }

    private void processReminder(ReminderDTO reminder, OffsetDateTime executionTime) {
        if (executionLogService.isAlreadyExecuted(reminder.getId(), reminder.getNextRunTime())) {
            log.info("Reminder {} already executed at {}, skipping", reminder.getId(), reminder.getNextRunTime());
            return;
        }

        String idempotencyKey = generateIdempotencyKey(reminder.getId(), reminder.getNextRunTime());
        NotificationMessage message = new NotificationMessage(
                reminder.getId(),
                reminder.getUserId(),
                reminder.getTitle(),
                reminder.getMessage(),
                executionTime,
                idempotencyKey
        );

        publishToSelectedChannels(reminder, message);

        if (reminder.getRrule() != null && !reminder.getRrule().isEmpty()) {
            executionLogService.logSuccess(reminder.getId(), reminder.getNextRunTime());
            updateNextRunTime(reminder);
        } else {
            reminderServiceClient.deactivateReminder(reminder.getId());
            log.info("Deactivated one-time reminder: {}", reminder.getId());
        }
    }

    private void publishToSelectedChannels(ReminderDTO reminder, NotificationMessage message) {
        if (reminder.getChannels() != null && reminder.getChannels().length > 0) {
            for (String channel : reminder.getChannels()) {
                switch (channel.toLowerCase()) {
                    case "email" -> {
                        notificationPublisher.publishToEmail(message);
                        log.info("Published to email channel for reminder: {}", reminder.getId());
                    }
                    case "sms" -> {
                        notificationPublisher.publishToSms(message);
                        log.info("Published to SMS channel for reminder: {}", reminder.getId());
                    }
                    case "push" -> {
                        notificationPublisher.publishToPush(message);
                        log.info("Published to push channel for reminder: {}", reminder.getId());
                    }
                    default -> log.warn("Unknown channel: {} for reminder: {}", channel, reminder.getId());
                }
            }
        } else {
            log.info("No channels specified, publishing to all channels for reminder: {}", reminder.getId());
            notificationPublisher.publishToAllChannels(message);
        }
    }

    private void updateNextRunTime(ReminderDTO reminder) {
        try {
            OffsetDateTime now = OffsetDateTime.now();
            log.debug("Computing next occurrence for reminder {} from now: {}", reminder.getId(), now);
            
            OffsetDateTime nextOccurrence;
            if (reminder.getReminderTime() != null) {
                nextOccurrence = rruleCalculator.computeNextOccurrence(
                        reminder.getRrule(),
                        reminder.getReminderTime(),
                        now
                );
            } else {
                nextOccurrence = rruleCalculator.computeNextOccurrence(
                        reminder.getRrule(),
                        now
                );
            }

            if (nextOccurrence != null) {
                reminderServiceClient.updateNextRunTime(reminder.getId(), nextOccurrence);
                log.info("Updated next run time for reminder {} to {}", reminder.getId(), nextOccurrence);
            } else {
                log.info("No more occurrences for reminder {}", reminder.getId());
            }
        } catch (Exception e) {
            log.error("Failed to update next run time for reminder: {}", reminder.getId(), e);
        }
    }

    private String generateIdempotencyKey(UUID reminderId, OffsetDateTime executionTime) {
        return reminderId + "_" + executionTime.toInstant().toEpochMilli();
    }
}
