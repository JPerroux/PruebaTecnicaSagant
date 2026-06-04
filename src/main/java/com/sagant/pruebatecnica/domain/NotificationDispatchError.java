package com.sagant.pruebatecnica.domain;

import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.Priority;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationDispatchError(
        UUID id,
        UUID notificationId,
        Channel channel,
        Priority priority,
        String errorType,
        String errorMessage,
        LocalDateTime failedAt
) {
    public static NotificationDispatchError from(Notification notification, Exception exception) {
        return new NotificationDispatchError(
                UUID.randomUUID(),
                notification.getId(),
                notification.getChannel(),
                notification.getPriority(),
                exception.getClass().getName(),
                exception.getMessage(),
                LocalDateTime.now()
        );
    }
}
