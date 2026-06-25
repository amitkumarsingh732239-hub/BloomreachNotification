package com.publish.Bloomreach_Notification.channel;

import com.publish.Bloomreach_Notification.entity.NotificationRecipient;
import com.publish.Bloomreach_Notification.enums.ChannelType;
import org.springframework.stereotype.Component;


//Email delivery is mocked using logs. In production, this can be integrated with SES/SendGrid/SMTP.
@Component
public class EmailNotificationChannel implements NotificationChannel {

    @Override
    public ChannelType getChannelType() {
        return ChannelType.EMAIL;
    }

    @Override
    public void send(NotificationRecipient recipient) {
        System.out.println("EMAIL sent to: "
                + recipient.getUser().getEmail()
                + " subject: Notification"
                + " message: "
                + recipient.getNotification().getMessage());
    }
}
