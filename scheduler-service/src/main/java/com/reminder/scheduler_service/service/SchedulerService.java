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

        notificationPublisher.publishToAllChannels(message);

        executionLogService.logSuccess(reminder.getId(), reminder.getNextRunTime());

        if (reminder.getRrule() != null && !reminder.getRrule().isEmpty()) {
            updateNextRunTime(reminder);
        }
    }

    private void updateNextRunTime(ReminderDTO reminder) {
        try {
            OffsetDateTime nextOccurrence = reminderServiceClient.computeNextOccurrence(
                    reminder.getRrule(),
                    reminder.getNextRunTime()
            );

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
