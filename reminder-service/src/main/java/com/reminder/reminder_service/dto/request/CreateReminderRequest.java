package com.reminder.reminder_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateReminderRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String message;

    private String rrule;

    private OffsetDateTime startTime;

    private LocalTime reminderTime;

    private String[] channels;
}
