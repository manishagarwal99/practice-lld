package org.example._3_notificationdesign.notifications;

public class NotificationFactory {
    public static INotification getNotification(NotificationEventType type, String payload) {
        return switch (type) {
            case NEW_MESSAGE -> new NewMessageNotification(payload);
            case FRIEND_REQUEST -> new FriendRequestNotification(payload);
            case SYSTEM_ALERT -> new SystemAlertNotification(payload);
            default -> throw new IllegalArgumentException("Unsupported type");
        };
    }
}
