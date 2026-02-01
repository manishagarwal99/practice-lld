package org.example._3_notificationdesign.pubsub;

import org.example._3_notificationdesign.notifications.NotificationEventType;

public record NotificationEvent(NotificationEventType type, int userId, String payload) {
}
