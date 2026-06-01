package com.reminder.notification_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdempotencyService {

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${notification.idempotency.ttl-hours}")
    private long ttlHours;

    private static final String KEY_PREFIX = "notification:idempotency:";

    public boolean tryMarkAsProcessed(String idempotencyKey, String channel) {
        try {
            String key = KEY_PREFIX + channel + ":" + idempotencyKey;
            String value = String.format("{\"channel\":\"%s\",\"processedAt\":\"%s\"}", 
                    channel, OffsetDateTime.now());
            
            Boolean success = redisTemplate.opsForValue().setIfAbsent(key, value, ttlHours, TimeUnit.HOURS);
            
            if (Boolean.TRUE.equals(success)) {
                log.debug("Successfully marked idempotency key as processed: {} for channel: {}", 
                        idempotencyKey, channel);
                return true;
            } else {
                log.info("Idempotency key already exists: {} - skipping duplicate", idempotencyKey);
                return false;
            }
        } catch (Exception e) {
            log.error("Failed to check/set idempotency key in Redis: {}", idempotencyKey, e);
            return true;
        }
    }
}
