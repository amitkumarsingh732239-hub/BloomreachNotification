package com.publish.Bloomreach_Notification.repository;

import com.publish.Bloomreach_Notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
}
