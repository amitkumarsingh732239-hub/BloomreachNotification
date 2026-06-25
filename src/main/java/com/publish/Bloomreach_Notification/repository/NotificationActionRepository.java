package com.publish.Bloomreach_Notification.repository;

import com.publish.Bloomreach_Notification.entity.NotificationAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationActionRepository extends JpaRepository<NotificationAction, UUID> {

    List<NotificationAction> findByNotificationId(UUID notificationId);
}
