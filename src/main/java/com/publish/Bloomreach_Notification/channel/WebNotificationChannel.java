package com.publish.Bloomreach_Notification.channel;

import com.publish.Bloomreach_Notification.entity.NotificationRecipient;
import com.publish.Bloomreach_Notification.enums.ChannelType;
import org.springframework.stereotype.Component;

//In production, WEB channel can use WebSocket/SSE.
@Component
public class WebNotificationChannel implements NotificationChannel {

    @Override
    public ChannelType getChannelType() {
        return ChannelType.WEB;
    }

    @Override
    public void send(NotificationRecipient recipient) {
        System.out.println("WEB notification sent to user: "
                + recipient.getUser().getEmail()
                + " message: "
                + recipient.getNotification().getMessage());
    }
}
