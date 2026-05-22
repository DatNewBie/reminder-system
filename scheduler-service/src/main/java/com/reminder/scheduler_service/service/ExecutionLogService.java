package com.reminder.scheduler_service.service;

import com.reminder.scheduler_service.entity.ExecutionLog;
import com.reminder.scheduler_service.repository.ExecutionLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExecutionLogService {

    private final ExecutionLogRepository executionLogRepository;

    public boolean isAlreadyExecuted(UUID reminderId, OffsetDateTime executionTime) {
        return executionLogRepository.existsByReminderIdAndExecutionTime(reminderId, executionTime);
    }

    @Transactional
    public void logSuccess(UUID reminderId, OffsetDateTime executionTime) {
        ExecutionLog executionLog = new ExecutionLog();
        executionLog.setReminderId(reminderId);
        executionLog.setExecutionTime(executionTime);
        executionLog.setStatus("SUCCESS");
        executionLogRepository.save(executionLog);
        log.info("Logged successful execution for reminder: {}", reminderId);
    }

    @Transactional
    public void logFailure(UUID reminderId, OffsetDateTime executionTime, String errorMessage) {
        ExecutionLog executionLog = new ExecutionLog();
        executionLog.setReminderId(reminderId);
        executionLog.setExecutionTime(executionTime);
        executionLog.setStatus("FAILED");
        executionLog.setErrorMessage(errorMessage);
        executionLogRepository.save(executionLog);
        log.error("Logged failed execution for reminder: {} - Error: {}", reminderId, errorMessage);
    }
}
