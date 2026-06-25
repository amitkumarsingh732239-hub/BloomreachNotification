package com.publish.Bloomreach_Notification.scheduler;

import com.publish.Bloomreach_Notification.service.NotificationDispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "notification.dispatch.scheduler.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class NotificationDispatchScheduler {

    private final NotificationDispatchService dispatchService;

    //runs every 30s
    @Scheduled(fixedDelay = 30000)
    public void dispatchPendingNotifications() {
        int count = dispatchService.dispatchPendingNotifications();

        if (count > 0) {
            System.out.println("Auto-dispatched " + count + " pending notifications");
        }
    }
}
