package org.example._3_notificationdesign.pubsub;

import org.example._3_notificationdesign.User;
import org.example._3_notificationdesign.UserRepository;
import org.example._3_notificationdesign.channel.ChannelFactory;
import org.example._3_notificationdesign.channel.ChannelType;
import org.example._3_notificationdesign.channel.IChannel;
import org.example._3_notificationdesign.notifications.INotification;
import org.example._3_notificationdesign.notifications.NotificationFactory;

import java.util.List;

public class NotificationService implements NotificationSubscriber{
    @Override
    public void handle(NotificationEvent event) {
        User user = UserRepository.getUserById(event.userId());
        if (user == null) {
            System.out.println("User not found!");
            return;
        }

        INotification notification = NotificationFactory.getNotification(event.type(), event.payload());

        List<ChannelType> subscribedChannelsByUserForEvent = user.getChannelsFor(event.type());
        for (ChannelType channelType : subscribedChannelsByUserForEvent) {
            IChannel channel = ChannelFactory.getChannel(channelType);
            channel.deliver(user, notification);
        }
    }
}
