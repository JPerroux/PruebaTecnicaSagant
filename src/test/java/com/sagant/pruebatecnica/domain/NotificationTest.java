package com.sagant.pruebatecnica.domain;

import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import com.sagant.pruebatecnica.common.enums.Priority;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class NotificationTest {

    @Test
    void createBuildsPendingNotificationWithDefaults() {
        Notification notification = Notification.create(
                "user@example.com",
                "Demo",
                "Mensaje de prueba",
                Channel.EMAIL,
                Priority.HIGH
        );

        assertThat(notification.getId()).isNotNull();
        assertThat(notification.getRecipient()).isEqualTo("user@example.com");
        assertThat(notification.getSubject()).isEqualTo("Demo");
        assertThat(notification.getBody()).isEqualTo("Mensaje de prueba");
        assertThat(notification.getChannel()).isEqualTo(Channel.EMAIL);
        assertThat(notification.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.PENDING);
        assertThat(notification.getCreatedAt()).isNotNull();
        assertThat(notification.getProcessedAt()).isNull();
    }

    @Test
    void markProcessedChangesStatusAndSetsProcessedAt() {
        Notification notification = Notification.create(
                "user@example.com",
                "Demo",
                "Mensaje de prueba",
                Channel.EMAIL,
                Priority.HIGH
        );

        Notification processed = notification.markProcessed();

        assertThat(processed).isSameAs(notification);
        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.PROCESSED);
        assertThat(notification.getProcessedAt()).isNotNull();
    }

    @Test
    void increasePriorityAfterFailureEscalatesLowToMediumAndMediumToHigh() {
        Notification notification = Notification.create(
                "user@example.com",
                "Demo",
                "Mensaje de prueba",
                Channel.EMAIL,
                Priority.LOW
        );

        notification.increasePriorityAfterFailure();
        assertThat(notification.getPriority()).isEqualTo(Priority.MEDIUM);

        notification.increasePriorityAfterFailure();
        assertThat(notification.getPriority()).isEqualTo(Priority.HIGH);
    }

    @Test
    void increasePriorityAfterFailureKeepsHighPriority() {
        Notification notification = Notification.create(
                "user@example.com",
                "Demo",
                "Mensaje de prueba",
                Channel.EMAIL,
                Priority.HIGH
        );

        notification.increasePriorityAfterFailure();

        assertThat(notification.getPriority()).isEqualTo(Priority.HIGH);
    }

    @Test
    void createRejectsMissingRequiredFields() {
        assertThatNullPointerException()
                .isThrownBy(() -> Notification.create(null, "Demo", "Body", Channel.EMAIL, Priority.HIGH))
                .withMessage("recipient must not be null");
    }
}
