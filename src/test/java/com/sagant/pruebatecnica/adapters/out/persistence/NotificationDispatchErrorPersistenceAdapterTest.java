package com.sagant.pruebatecnica.adapters.out.persistence;

import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.common.enums.Priority;
import com.sagant.pruebatecnica.domain.NotificationDispatchError;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationDispatchErrorPersistenceAdapterTest {

    @Mock
    private NotificationDispatchErrorJpaRepository repository;

    @InjectMocks
    private NotificationDispatchErrorPersistenceAdapter adapter;

    @Test
    void saveMapsDomainToEntityAndBack() {
        NotificationDispatchError error = new NotificationDispatchError(
                UUID.randomUUID(),
                UUID.randomUUID(),
                Channel.LOG,
                Priority.MEDIUM,
                IllegalStateException.class.getName(),
                "provider down",
                LocalDateTime.of(2026, 6, 4, 10, 15, 30)
        );
        when(repository.save(any(NotificationDispatchErrorEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NotificationDispatchError saved = adapter.save(error);

        ArgumentCaptor<NotificationDispatchErrorEntity> captor = ArgumentCaptor.forClass(NotificationDispatchErrorEntity.class);
        verify(repository).save(captor.capture());
        NotificationDispatchErrorEntity entity = captor.getValue();
        assertThat(entity.getNotificationId()).isEqualTo(error.notificationId());
        assertThat(entity.getPriority()).isEqualTo(Priority.MEDIUM);
        assertThat(entity.getErrorMessage()).isEqualTo("provider down");
        assertThat(saved).isEqualTo(error);
    }
}
