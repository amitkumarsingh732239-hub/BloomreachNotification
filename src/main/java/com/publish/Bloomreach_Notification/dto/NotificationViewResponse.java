package com.publish.Bloomreach_Notification.dto;

import com.publish.Bloomreach_Notification.enums.RecipientStatus;
import com.publish.Bloomreach_Notification.enums.Severity;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
public class NotificationViewResponse {

    private UUID notificationId;

    private String message;

    private Severity severity;

    private RecipientStatus status;

    private LocalDateTime createdAt;

    private List<ActionDto> actions;
}
