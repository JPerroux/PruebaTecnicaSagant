package com.sagant.pruebatecnica.application.service;

import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationRequestDto;
import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationResponseDto;
import com.sagant.pruebatecnica.application.port.out.NotificationDispatchErrorRepositoryPort;
import com.sagant.pruebatecnica.application.port.out.NotificationDispatcherPort;
import com.sagant.pruebatecnica.application.port.out.NotificationRepositoryPort;
import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import com.sagant.pruebatecnica.common.enums.Priority;
import com.sagant.pruebatecnica.domain.Notification;
import com.sagant.pruebatecnica.domain.NotificationDispatchError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepositoryPort notificationRepositoryPort;

    @Mock
    private NotificationDispatchErrorRepositoryPort notificationDispatchErrorRepositoryPort;

    @Mock
    private NotificationDispatcherPort notificationDispatcherPort;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(
                notificationRepositoryPort,
                notificationDispatchErrorRepositoryPort,
                List.of(notificationDispatcherPort)
        );
    }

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
        when(notificationDispatcherPort.supports(Channel.LOG)).thenReturn(true);

        int processed = notificationService.processPending();

        assertThat(processed).isEqualTo(2);
        assertThat(first.getStatus()).isEqualTo(NotificationStatus.PROCESSED);
        assertThat(second.getStatus()).isEqualTo(NotificationStatus.PROCESSED);
        verify(notificationDispatcherPort).dispatch(first);
        verify(notificationDispatcherPort).dispatch(second);
        verify(notificationRepositoryPort).save(first);
        verify(notificationRepositoryPort).save(second);
    }

    @Test
    void processPendingEscalatesPrioritySavesErrorAndContinuesWhenDispatchFails() {
        Notification failed = notification(Priority.LOW);
        Notification successful = notification(Priority.MEDIUM);
        when(notificationRepositoryPort.findPending()).thenReturn(List.of(failed, successful));
        when(notificationDispatcherPort.supports(Channel.LOG)).thenReturn(true);
        doThrow(new IllegalStateException("provider down"))
                .doNothing()
                .when(notificationDispatcherPort).dispatch(any(Notification.class));
        when(notificationDispatchErrorRepositoryPort.save(any(NotificationDispatchError.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        int processed = notificationService.processPending();

        assertThat(processed).isEqualTo(1);
        assertThat(failed.getStatus()).isEqualTo(NotificationStatus.PENDING);
        assertThat(failed.getPriority()).isEqualTo(Priority.MEDIUM);
        assertThat(failed.getProcessedAt()).isNull();
        assertThat(successful.getStatus()).isEqualTo(NotificationStatus.PROCESSED);

        ArgumentCaptor<NotificationDispatchError> errorCaptor = ArgumentCaptor.forClass(NotificationDispatchError.class);
        verify(notificationDispatchErrorRepositoryPort).save(errorCaptor.capture());
        NotificationDispatchError error = errorCaptor.getValue();
        assertThat(error.notificationId()).isEqualTo(failed.getId());
        assertThat(error.channel()).isEqualTo(Channel.LOG);
        assertThat(error.priority()).isEqualTo(Priority.MEDIUM);
        assertThat(error.errorType()).isEqualTo(IllegalStateException.class.getName());
        assertThat(error.errorMessage()).isEqualTo("provider down");
        assertThat(error.failedAt()).isNotNull();

        verify(notificationRepositoryPort).save(failed);
        verify(notificationRepositoryPort).save(successful);
        verify(notificationDispatcherPort).dispatch(failed);
        verify(notificationDispatcherPort).dispatch(successful);
    }

    @Test
    void processPendingEscalatesMediumToHighAndKeepsHighPriorityOnFailures() {
        Notification medium = notification(Priority.MEDIUM);
        Notification high = notification(Priority.HIGH);
        when(notificationRepositoryPort.findPending()).thenReturn(List.of(medium, high));
        when(notificationDispatcherPort.supports(Channel.LOG)).thenReturn(true);
        doThrow(new IllegalStateException("provider down"))
                .when(notificationDispatcherPort).dispatch(any(Notification.class));
        when(notificationDispatchErrorRepositoryPort.save(any(NotificationDispatchError.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        int processed = notificationService.processPending();

        assertThat(processed).isZero();
        assertThat(medium.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(high.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(medium.getStatus()).isEqualTo(NotificationStatus.PENDING);
        assertThat(high.getStatus()).isEqualTo(NotificationStatus.PENDING);
    }

    @Test
    void processPendingDispatchesBeforeSavingProcessedNotification() {
        Notification notification = notification();
        when(notificationRepositoryPort.findPending()).thenReturn(List.of(notification));
        when(notificationDispatcherPort.supports(Channel.LOG)).thenReturn(true);

        notificationService.processPending();

        InOrder inOrder = inOrder(notificationDispatcherPort, notificationRepositoryPort);
        inOrder.verify(notificationDispatcherPort).dispatch(notification);
        inOrder.verify(notificationRepositoryPort).save(notification);
    }

    private static Notification notification() {
        return notification(Priority.HIGH);
    }

    private static Notification notification(Priority priority) {
        return new Notification(
                UUID.randomUUID(),
                "user@example.com",
                "Demo",
                "Mensaje de prueba",
                NotificationStatus.PENDING,
                Channel.LOG,
                priority,
                LocalDateTime.now(),
                null
        );
    }
}
