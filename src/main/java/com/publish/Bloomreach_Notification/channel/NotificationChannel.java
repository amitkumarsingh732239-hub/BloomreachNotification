package com.publish.Bloomreach_Notification.channel;

import com.publish.Bloomreach_Notification.entity.NotificationRecipient;
import com.publish.Bloomreach_Notification.enums.ChannelType;

public interface NotificationChannel {

    ChannelType getChannelType();

    void send(NotificationRecipient recipient);
}