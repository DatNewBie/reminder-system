package com.reminder.scheduler_service.service;

import com.reminder.scheduler_service.dto.ReminderDTO;
import com.reminder.scheduler_service.dto.UpdateNextRunTimeRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderServiceClient {

    private final WebClient webClient;

    public List<ReminderDTO> getDueReminders(OffsetDateTime now) {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/internal/reminders/due")
                            .queryParam("now", now.toString())
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<ReminderDTO>>() {})
                    .block();
        } catch (Exception e) {
            log.error("Failed to fetch due reminders", e);
            return List.of();
        }
    }

    public OffsetDateTime computeNextOccurrence(String rrule, OffsetDateTime currentTime) {
        try {
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/internal/reminders/compute-next-occurrence")
                            .queryParam("rrule", rrule)
                            .queryParam("currentTime", currentTime.toString())
                            .build())
                    .retrieve()
                    .bodyToMono(OffsetDateTime.class)
                    .block();
        } catch (Exception e) {
            log.error("Failed to compute next occurrence for rrule: {}", rrule, e);
            return null;
        }
    }

    public void updateNextRunTime(UUID reminderId, OffsetDateTime nextRunTime) {
        try {
            webClient.put()
                    .uri("/internal/reminders/{id}/next-run-time", reminderId)
                    .bodyValue(new UpdateNextRunTimeRequest(nextRunTime))
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            log.info("Updated next run time for reminder: {} to {}", reminderId, nextRunTime);
        } catch (Exception e) {
            log.error("Failed to update next run time for reminder: {}", reminderId, e);
        }
    }
}
