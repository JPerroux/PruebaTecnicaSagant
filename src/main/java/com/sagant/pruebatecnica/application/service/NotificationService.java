package com.sagant.pruebatecnica.application.service;

import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationRequestDto;
import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationResponseDto;
import com.sagant.pruebatecnica.application.port.in.CreateNotificationUseCase;
import com.sagant.pruebatecnica.application.port.in.ProcessPendingNotificationsUseCase;
import com.sagant.pruebatecnica.application.port.out.NotificationRepositoryPort;
import com.sagant.pruebatecnica.common.mappers.NotificationMapper;
import com.sagant.pruebatecnica.domain.Notification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService implements CreateNotificationUseCase, ProcessPendingNotificationsUseCase {

    private final NotificationRepositoryPort notificationRepositoryPort;
    private static final NotificationMapper notificationMapper = NotificationMapper.INSTANCE;

    public NotificationService(NotificationRepositoryPort notificationRepositoryPort) {
        this.notificationRepositoryPort = notificationRepositoryPort;
    }

    @Override
    @Transactional
    public CreateNotificationResponseDto create(CreateNotificationRequestDto requestDto) {
        Notification  notification = notificationMapper.fromDtoToDomain(requestDto);
        return notificationMapper.fromDomainToDto(notificationRepositoryPort.save(notification));
    }

    @Override
    @Transactional
    public int processPending() {
        List<Notification> pendingNotifications = notificationRepositoryPort.findPending();
        pendingNotifications.stream()
                .map(Notification::markProcessed)
                .forEach(notificationRepositoryPort::save);
        return pendingNotifications.size();
    }
}
