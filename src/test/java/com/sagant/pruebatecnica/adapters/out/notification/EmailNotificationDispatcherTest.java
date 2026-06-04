package com.sagant.pruebatecnica.adapters.out.notification;

import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import com.sagant.pruebatecnica.common.enums.Priority;
import com.sagant.pruebatecnica.domain.Notification;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class EmailNotificationDispatcherTest {

    private final JavaMailSender javaMailSender = mock(JavaMailSender.class);
    private final EmailNotificationDispatcher dispatcher = new EmailNotificationDispatcher(
            javaMailSender,
            "notifications@example.com"
    );

    @Test
    void supportsOnlyEmailChannel() {
        assertThat(dispatcher.supports(Channel.EMAIL)).isTrue();
        assertThat(dispatcher.supports(Channel.LOG)).isFalse();
        assertThat(dispatcher.supports(Channel.SERVICE)).isFalse();
    }

    @Test
    void dispatchSendsSimpleEmailMessage() {
        Notification notification = new Notification(
                UUID.randomUUID(),
                "user@example.com",
                "Demo",
                "Mensaje de prueba",
                NotificationStatus.PENDING,
                Channel.EMAIL,
                Priority.HIGH,
                LocalDateTime.of(2026, 6, 4, 10, 15, 30),
                null
        );

        dispatcher.dispatch(notification);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(javaMailSender).send(captor.capture());
        SimpleMailMessage message = captor.getValue();
        assertThat(message.getFrom()).isEqualTo("notifications@example.com");
        assertThat(message.getTo()).containsExactly("user@example.com");
        assertThat(message.getSubject()).isEqualTo("Demo");
        assertThat(message.getText()).isEqualTo("Mensaje de prueba");
    }
}
