package com.publish.Bloomreach_Notification.service;

import com.publish.Bloomreach_Notification.dto.ActionDto;
import com.publish.Bloomreach_Notification.dto.CreateNotificationRequest;
import com.publish.Bloomreach_Notification.dto.CreateNotificationResponse;
import com.publish.Bloomreach_Notification.dto.NotificationViewResponse;
import com.publish.Bloomreach_Notification.entity.Notification;
import com.publish.Bloomreach_Notification.entity.NotificationAction;
import com.publish.Bloomreach_Notification.entity.NotificationRecipient;
import com.publish.Bloomreach_Notification.entity.User;
import com.publish.Bloomreach_Notification.enums.ChannelType;
import com.publish.Bloomreach_Notification.enums.RecipientStatus;
import com.publish.Bloomreach_Notification.repository.NotificationActionRepository;
import com.publish.Bloomreach_Notification.repository.NotificationRecipientRepository;
import com.publish.Bloomreach_Notification.repository.NotificationRepository;
import com.publish.Bloomreach_Notification.resolver.AudienceResolverFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationActionRepository actionRepository;
    private final AudienceResolverFactory audienceResolverFactory;

    @Transactional
    public CreateNotificationResponse createNotification(CreateNotificationRequest request) {

        Notification notification = new Notification();
        notification.setMessage(request.getMessage());
        notification.setSeverity(request.getSeverity());
        notification.setSourceService(request.getSourceService());
        notification.setCreatedAt(LocalDateTime.now());

        Notification savedNotification = notificationRepository.save(notification);

        List<User> users = audienceResolverFactory.resolve(request.getAudience());

        List<NotificationRecipient> recipients = users.stream()
                .flatMap(user -> request.getChannels().stream()
                        .map(channel -> {
                            NotificationRecipient recipient = new NotificationRecipient();
                            recipient.setNotification(savedNotification);
                            recipient.setUser(user);
                            recipient.setChannelType(channel);
                            recipient.setStatus(RecipientStatus.PENDING);
                            return recipient;
                        }))
                .toList();

        recipientRepository.saveAll(recipients);

        if (request.getActions() != null) {
            List<NotificationAction> actions = request.getActions().stream()
                    .map(actionDto -> {
                        NotificationAction action = new NotificationAction();
                        action.setNotification(savedNotification);
                        action.setLabel(actionDto.getLabel());
                        action.setUrl(actionDto.getUrl());
                        return action;
                    })
                    .toList();

            actionRepository.saveAll(actions);
        }

        return new CreateNotificationResponse(
                savedNotification.getId(),
                "ACCEPTED",
                recipients.size()
        );
    }

    public List<NotificationViewResponse> getWebNotificationsForUser(UUID userId) {

        List<NotificationRecipient> recipients =
                recipientRepository.findByUserIdAndChannelTypeOrderByNotificationCreatedAtDesc(
                        userId,
                        ChannelType.WEB
                );

        return recipients.stream()
                .map(recipient -> {
                    Notification notification = recipient.getNotification();

                    List<ActionDto> actions =
                            actionRepository.findByNotificationId(notification.getId())
                                    .stream()
                                    .map(action -> {
                                        ActionDto dto = new ActionDto();
                                        dto.setLabel(action.getLabel());
                                        dto.setUrl(action.getUrl());
                                        return dto;
                                    })
                                    .toList();

                    return new NotificationViewResponse(
                            notification.getId(),
                            notification.getMessage(),
                            notification.getSeverity(),
                            recipient.getStatus(),
                            notification.getCreatedAt(),
                            actions
                    );
                })
                .toList();
    }

    public long getUnreadCount(UUID userId) {
        return recipientRepository.countByUserIdAndChannelTypeAndStatus(
                userId,
                ChannelType.WEB,
                RecipientStatus.SENT // sent but not read by the user
        );
    }

    @Transactional
    public void markAsRead(UUID notificationId, UUID userId) {

        NotificationRecipient recipient =
                recipientRepository.findByNotificationIdAndUserIdAndChannelType(
                        notificationId,
                        userId,
                        ChannelType.WEB
                ).orElseThrow(() ->
                        new IllegalArgumentException("Notification not found for user")
                );

        recipient.setStatus(RecipientStatus.READ);
        recipient.setReadAt(LocalDateTime.now());

        recipientRepository.save(recipient);
    }
}
