package org.example._3_notificationdesign.channel;

import org.example._3_notificationdesign.notifications.INotification;
import org.example._3_notificationdesign.User;

public class EmailChannel implements IChannel {

    @Override
    public void deliver(User user, INotification notification) {
        System.out.println("[Email] to " + user.getName() + ": " + notification.format(user));
    }
}
