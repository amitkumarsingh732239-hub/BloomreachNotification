package com.publish.Bloomreach_Notification.service;

import com.publish.Bloomreach_Notification.channel.NotificationChannel;
import com.publish.Bloomreach_Notification.channel.NotificationChannelFactory;
import com.publish.Bloomreach_Notification.entity.NotificationRecipient;
import com.publish.Bloomreach_Notification.enums.RecipientStatus;
import com.publish.Bloomreach_Notification.repository.NotificationRecipientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationDispatchService {

    private final NotificationRecipientRepository recipientRepository;
    private final NotificationChannelFactory channelFactory;

    @Transactional
    public int dispatchPendingNotifications() {

        List<NotificationRecipient> pendingRecipients =
                recipientRepository.findByStatus(RecipientStatus.PENDING);

        for (NotificationRecipient recipient : pendingRecipients) {
            try {
                NotificationChannel channel =
                        channelFactory.getChannel(recipient.getChannelType());

                channel.send(recipient);

                recipient.setStatus(RecipientStatus.SENT);
                recipient.setDeliveredAt(LocalDateTime.now());

            } catch (Exception ex) {
                recipient.setStatus(RecipientStatus.FAILED);
            }
        }

        recipientRepository.saveAll(pendingRecipients);

        return pendingRecipients.size();
    }
}
