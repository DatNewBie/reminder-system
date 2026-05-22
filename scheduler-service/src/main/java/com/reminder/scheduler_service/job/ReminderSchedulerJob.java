package com.reminder.scheduler_service.job;

import com.reminder.scheduler_service.service.SchedulerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderSchedulerJob {

    private final RedissonClient redissonClient;
    private final SchedulerService schedulerService;

    @Value("${scheduler.lock-wait-time}")
    private long lockWaitTime;

    @Value("${scheduler.lock-lease-time}")
    private long lockLeaseTime;

    private static final String LOCK_KEY = "scheduler:lock";

    @Scheduled(fixedDelayString = "${scheduler.fixed-delay}")
    public void scheduleReminderProcessing() {
        RLock lock = redissonClient.getLock(LOCK_KEY);

        try {
            boolean acquired = lock.tryLock(lockWaitTime, lockLeaseTime, TimeUnit.SECONDS);

            if (acquired) {
                log.info("Lock acquired, processing reminders...");
                schedulerService.processReminders();
            } else {
                log.info("Lock not acquired, another instance is processing. Skipping this cycle.");
            }
        } catch (InterruptedException e) {
            log.error("Lock acquisition interrupted", e);
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("Error during reminder processing", e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("Lock released");
            }
        }
    }
}
