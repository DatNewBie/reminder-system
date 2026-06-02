package com.reminder.scheduler_service.service;

import lombok.extern.slf4j.Slf4j;
import net.fortuna.ical4j.model.DateList;
import net.fortuna.ical4j.model.DateTime;
import net.fortuna.ical4j.model.Recur;
import net.fortuna.ical4j.model.parameter.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
@Slf4j
public class RRuleCalculator {

    public OffsetDateTime computeNextOccurrence(String rrule, LocalTime reminderTime, OffsetDateTime currentTime) {
        log.debug("Computing next occurrence for rrule: {} with reminderTime: {} from: {}", rrule, reminderTime, currentTime);
        if (rrule == null || rrule.isBlank()) {
            log.debug("No rrule provided, returning null");
            return null;
        }
        
        try {
            Recur recur = new Recur(rrule);
            OffsetDateTime seedTime = currentTime.minusYears(1);
            DateTime seed = new DateTime(seedTime.toInstant().toEpochMilli());
            DateTime periodStart = seed;
            DateTime periodEnd = new DateTime(currentTime.plusYears(5).toInstant().toEpochMilli());
            
            DateList dates = recur.getDates(seed, periodStart, periodEnd, Value.DATE_TIME);
            log.debug("Generated {} dates from rrule", dates.size());
            
            OffsetDateTime nextOccurrence = dates.stream()
                    .map(d -> {
                        OffsetDateTime dateOnly = OffsetDateTime.ofInstant(Instant.ofEpochMilli(d.getTime()), currentTime.getOffset());
                        return dateOnly.toLocalDate()
                                .atTime(reminderTime)
                                .atZone(currentTime.getOffset())
                                .toOffsetDateTime();
                    })
                    .peek(dt -> log.debug("Generated date with reminderTime: {}, isAfter({}): {}", dt, currentTime, dt.isAfter(currentTime)))
                    .filter(dt -> dt.isAfter(currentTime))
                    .findFirst()
                    .orElse(null);
            log.debug("Computed next occurrence: {}", nextOccurrence);
            return nextOccurrence;
        } catch (Exception e) {
            log.error("Failed to compute next occurrence for rrule: {}", rrule, e);
            return null;
        }
    }

    public OffsetDateTime computeNextOccurrence(String rrule, OffsetDateTime currentTime) {
        log.debug("Computing next occurrence for rrule: {} from: {}", rrule, currentTime);
        if (rrule == null || rrule.isBlank()) {
            log.debug("No rrule provided, returning null");
            return null;
        }
        
        try {
            Recur recur = new Recur(rrule);
            OffsetDateTime seedTime = currentTime.minusYears(1);
            DateTime seed = new DateTime(seedTime.toInstant().toEpochMilli());
            DateTime periodStart = seed;
            DateTime periodEnd = new DateTime(currentTime.plusYears(5).toInstant().toEpochMilli());
            
            DateList dates = recur.getDates(seed, periodStart, periodEnd, Value.DATE_TIME);
            log.debug("Generated {} dates from rrule", dates.size());
            
            OffsetDateTime nextOccurrence = dates.stream()
                    .map(d -> OffsetDateTime.ofInstant(Instant.ofEpochMilli(d.getTime()), currentTime.getOffset()))
                    .peek(dt -> log.debug("Generated date: {}, isBefore({}): {}", dt, currentTime, dt.isBefore(currentTime)))
                    .filter(dt -> !dt.isBefore(currentTime))
                    .findFirst()
                    .orElse(null);
            log.debug("Computed next occurrence: {}", nextOccurrence);
            return nextOccurrence;
        } catch (Exception e) {
            log.error("Failed to compute next occurrence for rrule: {}", rrule, e);
            return null;
        }
    }
}
