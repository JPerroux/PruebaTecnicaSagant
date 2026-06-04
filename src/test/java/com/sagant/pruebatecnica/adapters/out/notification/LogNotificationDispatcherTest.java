package com.sagant.pruebatecnica.adapters.out.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import com.sagant.pruebatecnica.common.enums.Priority;
import com.sagant.pruebatecnica.domain.Notification;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class LogNotificationDispatcherTest {

    private final ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json()
            .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .build();
    private final LogNotificationDispatcher dispatcher = new LogNotificationDispatcher(objectMapper);

    @Test
    void supportsOnlyLogChannel() {
        assertThat(dispatcher.supports(Channel.LOG)).isTrue();
        assertThat(dispatcher.supports(Channel.EMAIL)).isFalse();
        assertThat(dispatcher.supports(Channel.SERVICE)).isFalse();
    }

    @Test
    void dispatchWritesStructuredJsonLog(CapturedOutput output) {
        UUID id = UUID.randomUUID();
        Notification notification = new Notification(
                id,
                "user@example.com",
                "Demo",
                "Mensaje de prueba",
                NotificationStatus.PENDING,
                Channel.LOG,
                Priority.HIGH,
                LocalDateTime.of(2026, 6, 4, 10, 15, 30),
                null
        );

        dispatcher.dispatch(notification);

        assertThat(output).contains("\"notificationId\":\"" + id + "\"");
        assertThat(output).contains("\"recipient\":\"user@example.com\"");
        assertThat(output).contains("\"subject\":\"Demo\"");
        assertThat(output).contains("\"body\":\"Mensaje de prueba\"");
        assertThat(output).contains("\"priority\":\"HIGH\"");
        assertThat(output).contains("\"createdAt\":\"2026-06-04T10:15:30\"");
    }
}
