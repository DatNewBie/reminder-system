package com.reminder.scheduler_service.service;

import com.reminder.scheduler_service.dto.ReminderDTO;
import com.reminder.scheduler_service.dto.UpdateNextRunTimeRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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
            log.info("Calling getDueReminders with now: {}", now);
            String encodedNow = URLEncoder.encode(now.toString(), StandardCharsets.UTF_8);
            String urlString = "http://localhost:8081/internal/reminders/due?now=" + encodedNow;
            URI uri = URI.create(urlString);
            log.info("Built URI: {}", uri);
            
            return webClient.get()
                    .uri(uri)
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
            String encodedRrule = URLEncoder.encode(rrule, StandardCharsets.UTF_8);
            String encodedCurrentTime = URLEncoder.encode(currentTime.toString(), StandardCharsets.UTF_8);
            String urlString = "http://localhost:8081/internal/reminders/compute-next-occurrence?rrule=" 
                    + encodedRrule + "&currentTime=" + encodedCurrentTime;
            URI uri = URI.create(urlString);
            
            return webClient.get()
                    .uri(uri)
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

    public void deactivateReminder(UUID reminderId) {
        try {
            webClient.put()
                    .uri("/internal/reminders/{id}/deactivate", reminderId)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            log.info("Deactivated reminder: {}", reminderId);
        } catch (Exception e) {
            log.error("Failed to deactivate reminder: {}", reminderId, e);
        }
    }
}
