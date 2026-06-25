package com.publish.Bloomreach_Notification.repository;

import com.publish.Bloomreach_Notification.entity.NotificationRecipient;
import com.publish.Bloomreach_Notification.enums.ChannelType;
import com.publish.Bloomreach_Notification.enums.RecipientStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRecipientRepository extends JpaRepository<NotificationRecipient, UUID> {

    List<NotificationRecipient> findByStatus(RecipientStatus status);

    List<NotificationRecipient> findByUserIdAndChannelTypeOrderByNotificationCreatedAtDesc(
            UUID userId,
            ChannelType channelType
    );

    long countByUserIdAndChannelTypeAndStatus(
            UUID userId,
            ChannelType channelType,
            RecipientStatus status
    );

    Optional<NotificationRecipient> findByNotificationIdAndUserIdAndChannelType(
            UUID notificationId,
            UUID userId,
            ChannelType channelType
    );
}
