package com.publish.Bloomreach_Notification.channel;

import com.publish.Bloomreach_Notification.enums.ChannelType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class NotificationChannelFactory {

    private final Map<ChannelType, NotificationChannel> channelMap;

    public NotificationChannelFactory(List<NotificationChannel> channels) {
        this.channelMap = channels.stream()
                .collect(Collectors.toMap(
                        NotificationChannel::getChannelType,
                        Function.identity()
                ));
    }

    public NotificationChannel getChannel(ChannelType channelType) {
        NotificationChannel channel = channelMap.get(channelType);

        if (channel == null) {
            throw new IllegalArgumentException("Unsupported channel type: " + channelType);
        }

        return channel;
    }
}
