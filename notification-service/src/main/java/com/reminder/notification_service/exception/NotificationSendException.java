package com.reminder.notification_service.exception;

public class NotificationSendException extends RuntimeException {
    public NotificationSendException(String channel, String message, Throwable cause) {
        super("Failed to send " + channel + " notification: " + message, cause);
    }
}
