package org.example._3_notificationdesign;

import org.example._3_notificationdesign.channel.ChannelType;
import org.example._3_notificationdesign.notifications.NotificationEventType;
import org.example._3_notificationdesign.pubsub.NotificationEvent;
import org.example._3_notificationdesign.pubsub.NotificationPublisher;
import org.example._3_notificationdesign.pubsub.NotificationService;

import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Setup users and preferences
        User user1 = new User(
            101,
            "Manish",
            Arrays.asList(
                new UserPreference(NotificationEventType.NEW_MESSAGE, Arrays.asList(ChannelType.EMAIL, ChannelType.IN_APP)),
                new UserPreference(NotificationEventType.SYSTEM_ALERT, List.of(ChannelType.SMS))
            )
        );

        UserRepository.addUser(user1);

        // Setup pub-sub
        NotificationPublisher publisher = new NotificationPublisher();
        NotificationService service = new NotificationService();
        publisher.subscribe(service);

        // Publish events
        publisher.publish(new NotificationEvent(NotificationEventType.NEW_MESSAGE, 101, "Hello Manish!"));
        publisher.publish(new NotificationEvent(NotificationEventType.FRIEND_REQUEST, 101, "Ravi"));
        publisher.publish(new NotificationEvent(NotificationEventType.SYSTEM_ALERT, 101, "Server down!"));
    }
}
