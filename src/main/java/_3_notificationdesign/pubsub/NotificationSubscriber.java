package _3_notificationdesign.pubsub;

public interface NotificationSubscriber {
    void handle(NotificationEvent event);
}
