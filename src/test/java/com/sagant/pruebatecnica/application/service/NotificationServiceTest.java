package com.sagant.pruebatecnica.application.service;

import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationRequestDto;
import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationResponseDto;
import com.sagant.pruebatecnica.application.port.out.NotificationRepositoryPort;
import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import com.sagant.pruebatecnica.common.enums.Priority;
import com.sagant.pruebatecnica.domain.Notification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepositoryPort notificationRepositoryPort;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void createPersistsPendingNotificationAndReturnsResponse() {
        CreateNotificationRequestDto request = CreateNotificationRequestDto.builder()
                .recipient("user@example.com")
                .subject("Demo")
                .body("Mensaje de prueba")
                .channel(Channel.EMAIL)
                .priority(Priority.HIGH)
                .build();

        when(notificationRepositoryPort.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateNotificationResponseDto response = notificationService.create(request);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepositoryPort).save(captor.capture());
        Notification saved = captor.getValue();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(NotificationStatus.PENDING);
        assertThat(saved.getProcessedAt()).isNull();
        assertThat(response.getId()).isEqualTo(saved.getId());
        assertThat(response.getBody()).isEqualTo("Mensaje de prueba");
        assertThat(response.getStatus()).isEqualTo(NotificationStatus.PENDING);
    }

    @Test
    void processPendingMarksAndSavesEachPendingNotification() {
        Notification first = notification();
        Notification second = notification();
        when(notificationRepositoryPort.findPending()).thenReturn(List.of(first, second));

        int processed = notificationService.processPending();

        assertThat(processed).isEqualTo(2);
        assertThat(first.getStatus()).isEqualTo(NotificationStatus.PROCESSED);
        assertThat(second.getStatus()).isEqualTo(NotificationStatus.PROCESSED);
        verify(notificationRepositoryPort).save(first);
        verify(notificationRepositoryPort).save(second);
    }

    private static Notification notification() {
        return new Notification(
                UUID.randomUUID(),
                "user@example.com",
                "Demo",
                "Mensaje de prueba",
                NotificationStatus.PENDING,
                Channel.EMAIL,
                Priority.HIGH,
                LocalDateTime.now(),
                null
        );
    }
}
