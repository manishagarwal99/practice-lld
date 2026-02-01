package org.example._3_notificationdesign.channel;

import org.example._3_notificationdesign.notifications.INotification;
import org.example._3_notificationdesign.User;

public interface IChannel {
    void deliver(User user, INotification notification);
}
