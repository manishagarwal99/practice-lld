package org.example._3_notificationdesign.channel;


public class ChannelFactory {
    public static IChannel getChannel(ChannelType type) {
        switch (type) {
            case EMAIL: return new EmailChannel();
//            case SMS: return new SmsChannel();
//            case PUSH: return new PushChannel();
//            case IN_APP: return new InAppChannel();
            default: throw new IllegalArgumentException("Unsupported channel");
        }
    }
}
