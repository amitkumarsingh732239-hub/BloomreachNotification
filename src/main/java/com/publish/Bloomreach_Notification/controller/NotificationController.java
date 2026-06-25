package com.publish.Bloomreach_Notification.controller;

import com.publish.Bloomreach_Notification.dto.CreateNotificationRequest;
import com.publish.Bloomreach_Notification.dto.CreateNotificationResponse;
import com.publish.Bloomreach_Notification.service.NotificationDispatchService;
import com.publish.Bloomreach_Notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.publish.Bloomreach_Notification.dto.NotificationViewResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationDispatchService dispatchService;

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CreateNotificationResponse createNotification(
            @Valid @RequestBody CreateNotificationRequest request
    ) {
        return notificationService.createNotification(request);
    }

    // automated for every 30sec, this one is for testing
    @PostMapping("/dispatch")
    public String dispatchPendingNotifications() {
        int count = dispatchService.dispatchPendingNotifications();
        return "Dispatched " + count + " pending notifications";
    }

    @GetMapping("/me")
    public List<NotificationViewResponse> getMyNotifications(
            @RequestHeader("X-User-Id") UUID userId
    ) {
        return notificationService.getWebNotificationsForUser(userId);
    }

    @GetMapping("/me/unread-count")
    public Map<String, Long> getUnreadCount(
            @RequestHeader("X-User-Id") UUID userId
    ) {
        long count = notificationService.getUnreadCount(userId);
        return Map.of("unreadCount", count);
    }

    @PatchMapping("/{notificationId}/read")
    public Map<String, String> markAsRead(
            @PathVariable UUID notificationId,
            @RequestHeader("X-User-Id") UUID userId
    ) {
        notificationService.markAsRead(notificationId, userId);
        return Map.of("status", "READ");
    }
}
