package com.sagant.pruebatecnica.adapters.out.persistence;

import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import com.sagant.pruebatecnica.common.enums.Priority;
import com.sagant.pruebatecnica.domain.Notification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class NotificationPersistenceAdapterTest {

    @Mock
    private NotificationJpaRepository notificationJpaRepository;

    @InjectMocks
    private NotificationPersistenceAdapter notificationPersistenceAdapter;

    @Test
    void saveMapsDomainToEntityAndBack() {
        Notification notification = notification();
        when(notificationJpaRepository.save(any(NotificationEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Notification saved = notificationPersistenceAdapter.save(notification);

        assertThat(saved.getId()).isEqualTo(notification.getId());
        assertThat(saved.getRecipient()).isEqualTo("user@example.com");
        assertThat(saved.getStatus()).isEqualTo(NotificationStatus.PENDING);
    }

    @Test
    void findPendingUsesPriorityOrderedPendingStatusQuery() {
        NotificationEntity entity = entity();
        when(notificationJpaRepository.findPendingOrderedByPriority(NotificationStatus.PENDING))
                .thenReturn(List.of(entity));

        List<Notification> notifications = notificationPersistenceAdapter.findPending();

        assertThat(notifications).hasSize(1);
        verify(notificationJpaRepository).findPendingOrderedByPriority(NotificationStatus.PENDING);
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
                LocalDateTime.of(2026, 6, 4, 10, 15, 30),
                null
        );
    }

    private static NotificationEntity entity() {
        Notification notification = notification();
        NotificationEntity entity = new NotificationEntity();
        entity.setId(notification.getId());
        entity.setRecipient(notification.getRecipient());
        entity.setSubject(notification.getSubject());
        entity.setBody(notification.getBody());
        entity.setStatus(notification.getStatus());
        entity.setChannel(notification.getChannel());
        entity.setPriority(notification.getPriority());
        entity.setCreatedAt(notification.getCreatedAt());
        entity.setProcessedAt(notification.getProcessedAt());
        return entity;
    }
}
