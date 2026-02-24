package _3_notificationdesign.pubsub;

import _3_notificationdesign.notifications.NotificationEventType;

public record NotificationEvent(NotificationEventType type, int userId, String payload) {
}
