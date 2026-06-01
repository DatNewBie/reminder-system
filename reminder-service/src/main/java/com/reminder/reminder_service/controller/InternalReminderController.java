package com.reminder.reminder_service.controller;

import com.reminder.reminder_service.dto.request.UpdateNextRunTimeRequest;
import com.reminder.reminder_service.dto.response.InternalReminderDTO;
import com.reminder.reminder_service.service.ReminderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/internal/reminders")
@RequiredArgsConstructor
public class InternalReminderController {

    private final ReminderService reminderService;

    @GetMapping("/due")
    public ResponseEntity<List<InternalReminderDTO>> getDueReminders(@RequestParam String now) {
        try {
            OffsetDateTime dateTime = OffsetDateTime.parse(now);
            return ResponseEntity.ok(reminderService.findDueRemindersDTO(dateTime));
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse datetime: '" + now + "'", e);
        }
    }

    @PutMapping("/{id}/next-run-time")
    public ResponseEntity<Void> updateNextRunTime(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateNextRunTimeRequest request) {
        reminderService.updateNextRunTime(id, request.getNextRunTime());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/compute-next-occurrence")
    public ResponseEntity<OffsetDateTime> computeNextOccurrence(
            @RequestParam String rrule,
            @RequestParam String currentTime) {
        OffsetDateTime dateTime = OffsetDateTime.parse(currentTime);
        OffsetDateTime nextOccurrence = reminderService.computeNextOccurrence(rrule, dateTime);
        return ResponseEntity.ok(nextOccurrence);
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateReminder(@PathVariable UUID id) {
        reminderService.deactivateReminder(id);
        return ResponseEntity.noContent().build();
    }
}
