package org.example._3_notificationdesign.pubsub;

import java.util.ArrayList;
import java.util.List;

public class NotificationPublisher {
    private final List<NotificationSubscriber> subscribers = new ArrayList<>();

    public void subscribe(NotificationSubscriber subscriber) {
        subscribers.add(subscriber);
    }

    public void publish(NotificationEvent event) {
        for (NotificationSubscriber subscriber : subscribers) {
            subscriber.handle(event);
        }
    }

//    we can use this to handle concurrent requests
//    private final ExecutorService executor = Executors.newFixedThreadPool(100); // adjust pool size as needed
//    public void publishV2(NotificationEvent event) {
//        executor.submit(() -> {
//            for (NotificationSubscriber subscriber : subscribers) {
//                try {
//                    subscriber.handle(event);
//                } catch (Exception e) {
//                    System.err.println("Error handling event for subscriber: " + e.getMessage());
//                }
//            }
//        });
//    }
}
