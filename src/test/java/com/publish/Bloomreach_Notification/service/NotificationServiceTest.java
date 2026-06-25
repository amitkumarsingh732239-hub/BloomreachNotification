package com.publish.Bloomreach_Notification.service;

import com.publish.Bloomreach_Notification.dto.ActionDto;
import com.publish.Bloomreach_Notification.dto.AudienceDto;
import com.publish.Bloomreach_Notification.dto.CreateNotificationRequest;
import com.publish.Bloomreach_Notification.dto.CreateNotificationResponse;
import com.publish.Bloomreach_Notification.enums.AudienceType;
import com.publish.Bloomreach_Notification.enums.ChannelType;
import com.publish.Bloomreach_Notification.enums.Severity;
import com.publish.Bloomreach_Notification.repository.NotificationActionRepository;
import com.publish.Bloomreach_Notification.repository.NotificationRecipientRepository;
import com.publish.Bloomreach_Notification.repository.NotificationRepository;
import com.publish.Bloomreach_Notification.entity.NotificationRecipient;
import com.publish.Bloomreach_Notification.enums.RecipientStatus;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "notification.dispatch.scheduler.enabled=false")
class NotificationServiceTest {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationRecipientRepository recipientRepository;

    @Autowired
    private NotificationActionRepository actionRepository;

    @Autowired
    private NotificationDispatchService dispatchService;

    @BeforeEach
    void cleanUp() {
        actionRepository.deleteAll();
        recipientRepository.deleteAll();
        notificationRepository.deleteAll();
    }

    @Test
    void shouldCreateNotificationForGroupAudience() {
        AudienceDto audience = new AudienceDto();
        audience.setType(AudienceType.GROUP);
        audience.setValue("ADMINISTRATORS");

        ActionDto action = new ActionDto();
        action.setLabel("View Details");
        action.setUrl("/maintenance");

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setMessage("System maintenance tonight");
        request.setSeverity(Severity.HIGH);
        request.setSourceService("admin-service");
        request.setAudience(audience);
        request.setChannels(List.of(ChannelType.WEB, ChannelType.EMAIL));
        request.setActions(List.of(action));

        CreateNotificationResponse response =
                notificationService.createNotification(request);

        assertNotNull(response.getNotificationId());
        assertEquals("ACCEPTED", response.getStatus());

        // 2 ADMINISTRATORS users × 2 channels = 4 recipient rows
        assertEquals(4, response.getRecipientCount());

        assertEquals(1, notificationRepository.count());
        assertEquals(4, recipientRepository.count());
        assertEquals(1, actionRepository.count());
    }

    @Test
    void shouldDispatchPendingNotificationsAndMarkAsSent() {
        AudienceDto audience = new AudienceDto();
        audience.setType(AudienceType.GROUP);
        audience.setValue("ADMINISTRATORS");

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setMessage("System maintenance tonight");
        request.setSeverity(Severity.HIGH);
        request.setSourceService("admin-service");
        request.setAudience(audience);
        request.setChannels(List.of(ChannelType.WEB, ChannelType.EMAIL));

        notificationService.createNotification(request);

        assertEquals(4, recipientRepository.count());

        List<NotificationRecipient> pendingRecipients =
                recipientRepository.findByStatus(RecipientStatus.PENDING);

        assertEquals(4, pendingRecipients.size());

        int dispatchedCount = dispatchService.dispatchPendingNotifications();

        assertEquals(4, dispatchedCount);

        List<NotificationRecipient> sentRecipients =
                recipientRepository.findByStatus(RecipientStatus.SENT);

        assertEquals(4, sentRecipients.size());

        sentRecipients.forEach(recipient ->
                assertNotNull(recipient.getDeliveredAt())
        );
    }

    @Test
    void shouldMarkWebNotificationAsRead() {
        AudienceDto audience = new AudienceDto();
        audience.setType(AudienceType.GROUP);
        audience.setValue("ADMINISTRATORS");

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setMessage("System maintenance tonight");
        request.setSeverity(Severity.HIGH);
        request.setSourceService("admin-service");
        request.setAudience(audience);
        request.setChannels(List.of(ChannelType.WEB, ChannelType.EMAIL));

        CreateNotificationResponse response =
                notificationService.createNotification(request);

        dispatchService.dispatchPendingNotifications();

        UUID userId = UUID.fromString("11111111-1111-1111-1111-111111111111");

        notificationService.markAsRead(response.getNotificationId(), userId);

        NotificationRecipient recipient =
                recipientRepository.findByNotificationIdAndUserIdAndChannelType(
                        response.getNotificationId(),
                        userId,
                        ChannelType.WEB
                ).orElseThrow();

        assertEquals(RecipientStatus.READ, recipient.getStatus());
        assertNotNull(recipient.getReadAt());
    }

    @Test
    void shouldReturnUnreadCountAndUpdateAfterRead() {
        AudienceDto audience = new AudienceDto();
        audience.setType(AudienceType.GROUP);
        audience.setValue("ADMINISTRATORS");

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setMessage("System maintenance tonight");
        request.setSeverity(Severity.HIGH);
        request.setSourceService("admin-service");
        request.setAudience(audience);
        request.setChannels(List.of(ChannelType.WEB, ChannelType.EMAIL));

        CreateNotificationResponse response =
                notificationService.createNotification(request);

        dispatchService.dispatchPendingNotifications();

        UUID userId = UUID.fromString("11111111-1111-1111-1111-111111111111");

        long unreadCountBeforeRead =
                notificationService.getUnreadCount(userId);

        assertEquals(1, unreadCountBeforeRead);

        notificationService.markAsRead(response.getNotificationId(), userId);

        long unreadCountAfterRead =
                notificationService.getUnreadCount(userId);

        assertEquals(0, unreadCountAfterRead);
    }
}
