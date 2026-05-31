package com.reminder.notification_service.exception;

public class DuplicateNotificationException extends RuntimeException {
    public DuplicateNotificationException(String idempotencyKey) {
        super("Notification already processed with idempotency key: " + idempotencyKey);
    }
}
