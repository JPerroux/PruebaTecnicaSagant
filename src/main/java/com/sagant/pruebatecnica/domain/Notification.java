package com.sagant.pruebatecnica.domain;

import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import com.sagant.pruebatecnica.common.enums.Priority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Notification {

    private UUID id;
    private String recipient;
    private String subject;
    private String body;
    private NotificationStatus status;
    private Channel channel;
    private Priority priority;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;

    public static Notification create(String recipient, String subject, String body, Channel channel, Priority priority) {
        Objects.requireNonNull(recipient, "recipient must not be null");
        Objects.requireNonNull(subject, "subject must not be null");
        Objects.requireNonNull(body, "body must not be null");
        Objects.requireNonNull(channel, "channel must not be null");
        Objects.requireNonNull(priority, "priority must not be null");

        return new Notification(
                UUID.randomUUID(),
                recipient,
                subject,
                body,
                NotificationStatus.PENDING,
                channel,
                priority,
                LocalDateTime.now(),
                null
        );
    }

    public Notification markProcessed() {
        status = NotificationStatus.PROCESSED;
        processedAt = LocalDateTime.now();
        return this;
    }

    public void increasePriorityAfterFailure() {
        if (priority == Priority.LOW) {
            priority = Priority.MEDIUM;
        } else if (priority == Priority.MEDIUM) {
            priority = Priority.HIGH;
        }
    }
}
