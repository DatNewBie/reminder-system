package com.reminder.scheduler_service.repository;

import com.reminder.scheduler_service.entity.ExecutionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, UUID> {

    @Query("SELECT COUNT(e) > 0 FROM ExecutionLog e WHERE e.reminderId = :reminderId AND e.executionTime = :executionTime AND e.status = 'SUCCESS'")
    boolean existsByReminderIdAndExecutionTime(@Param("reminderId") UUID reminderId, @Param("executionTime") OffsetDateTime executionTime);
}
