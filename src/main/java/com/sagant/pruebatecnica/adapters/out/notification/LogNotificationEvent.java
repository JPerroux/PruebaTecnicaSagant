package com.sagant.pruebatecnica.adapters.out.notification;

import com.sagant.pruebatecnica.common.enums.Priority;

import java.time.LocalDateTime;
import java.util.UUID;

public record LogNotificationEvent(
        UUID notificationId,
        String recipient,
        String subject,
        String body,
        Priority priority,
        LocalDateTime createdAt
) {
}
