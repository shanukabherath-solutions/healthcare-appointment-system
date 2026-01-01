package model;

import java.time.LocalDateTime;

public class Notification {
    private String notificationId;
    private String recipientId;
    private RecipientType recipientType;
    private String title;
    private String message;
    private LocalDateTime timestamp;
    private boolean isRead;
    private NotificationType type;

    public enum RecipientType {
        PATIENT, DOCTOR
    }

    public enum NotificationType {
        APPOINTMENT_REMINDER,
        APPOINTMENT_CONFIRMATION,
        APPOINTMENT_CANCELLATION,
        APPOINTMENT_RESCHEDULE,
        APPOINTMENT_DELAY,
        NEW_APPOINTMENT,
        SCHEDULE_CHANGE
    }

    public Notification(String notificationId, String recipientId, 
                        RecipientType recipientType, String title, 
                        String message, NotificationType type) {
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.recipientType = recipientType;
        this.title = title;
        this.message = message;
        this.type = type;
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
    }

    // Getters and Setters
    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { 
        this.notificationId = notificationId; 
    }

    public String getRecipientId() { return recipientId; }
    public void setRecipientId(String recipientId) { this.recipientId = recipientId; }

    public RecipientType getRecipientType() { return recipientType; }
    public void setRecipientType(RecipientType recipientType) { 
        this.recipientType = recipientType; 
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }

    @Override
    public String toString() {
        return title + " - " + timestamp;
    }
}

