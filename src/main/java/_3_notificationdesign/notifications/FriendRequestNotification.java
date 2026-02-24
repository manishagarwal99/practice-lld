package _3_notificationdesign.notifications;

import _3_notificationdesign.User;

public class FriendRequestNotification implements INotification{
    private final String requester;

    public FriendRequestNotification(String requester) { this.requester = requester; }

    @Override
    public String format(User user) {
        return requester + " sent you a friend request!";
    }
}
