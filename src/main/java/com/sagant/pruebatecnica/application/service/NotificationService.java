package com.sagant.pruebatecnica.application.service;

import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationRequestDto;
import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationResponseDto;
import com.sagant.pruebatecnica.application.port.in.CreateNotificationUseCase;
import com.sagant.pruebatecnica.application.port.in.ProcessPendingNotificationsUseCase;
import com.sagant.pruebatecnica.application.port.out.NotificationDispatchErrorRepositoryPort;
import com.sagant.pruebatecnica.application.port.out.NotificationDispatcherPort;
import com.sagant.pruebatecnica.application.port.out.NotificationRepositoryPort;
import com.sagant.pruebatecnica.common.mappers.NotificationMapper;
import com.sagant.pruebatecnica.domain.Notification;
import com.sagant.pruebatecnica.domain.NotificationDispatchError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService implements CreateNotificationUseCase, ProcessPendingNotificationsUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);
    private static final NotificationMapper notificationMapper = NotificationMapper.INSTANCE;

    private final NotificationRepositoryPort notificationRepositoryPort;
    private final NotificationDispatchErrorRepositoryPort notificationDispatchErrorRepositoryPort;
    private final List<NotificationDispatcherPort> notificationDispatcherPorts;

    public NotificationService(
            NotificationRepositoryPort notificationRepositoryPort,
            NotificationDispatchErrorRepositoryPort notificationDispatchErrorRepositoryPort,
            List<NotificationDispatcherPort> notificationDispatcherPorts
    ) {
        this.notificationRepositoryPort = notificationRepositoryPort;
        this.notificationDispatchErrorRepositoryPort = notificationDispatchErrorRepositoryPort;
        this.notificationDispatcherPorts = notificationDispatcherPorts;
    }

    @Override
    @Transactional
    public CreateNotificationResponseDto create(CreateNotificationRequestDto requestDto) {
        Notification notification = notificationMapper.fromDtoToDomain(requestDto);
        return notificationMapper.fromDomainToDto(notificationRepositoryPort.save(notification));
    }

    @Override
    @Transactional
    public int processPending() {
        List<Notification> pendingNotifications = notificationRepositoryPort.findPending();
        int processed = 0;
        for (Notification notification : pendingNotifications) {
            if (process(notification)) {
                processed++;
            }
        }
        return processed;
    }

    private boolean process(Notification notification) {
        try {
            dispatch(notification);
            notification.markProcessed();
            notificationRepositoryPort.save(notification);
            return true;
        } catch (Exception exception) {
            LOGGER.error("Failed to dispatch notification {}", notification.getId(), exception);
            notification.increasePriorityAfterFailure();
            notificationRepositoryPort.save(notification);
            notificationDispatchErrorRepositoryPort.save(NotificationDispatchError.from(notification, exception));
            return false;
        }
    }

    private void dispatch(Notification notification) {
        notificationDispatcherPorts.stream()
                .filter(dispatcher -> dispatcher.supports(notification.getChannel()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported notification channel: " + notification.getChannel()))
                .dispatch(notification);
    }
}
