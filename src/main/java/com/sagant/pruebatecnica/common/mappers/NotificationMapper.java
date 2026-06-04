package com.sagant.pruebatecnica.common.mappers;

import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationRequestDto;
import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationResponseDto;
import com.sagant.pruebatecnica.adapters.out.persistence.NotificationEntity;
import com.sagant.pruebatecnica.domain.Notification;

public final class NotificationMapper {

    public static final NotificationMapper INSTANCE = new NotificationMapper();

    private NotificationMapper() {
    }

    public Notification toDomain(NotificationEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Notification(
                entity.getId(),
                entity.getRecipient(),
                entity.getSubject(),
                entity.getBody(),
                entity.getStatus(),
                entity.getChannel(),
                entity.getPriority(),
                entity.getCreatedAt(),
                entity.getProcessedAt()
        );
    }

    public NotificationEntity toEntity(Notification notification) {
        if (notification == null) {
            return null;
        }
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

    public Notification fromDtoToDomain(CreateNotificationRequestDto requestDto) {
        return Notification.create(
                requestDto.getRecipient(),
                requestDto.getSubject(),
                requestDto.getBody(),
                requestDto.getChannel(),
                requestDto.getPriority()
        );
    }

    public CreateNotificationResponseDto fromDomainToDto(Notification notification) {
        return CreateNotificationResponseDto.builder()
                .id(notification.getId())
                .recipient(notification.getRecipient())
                .subject(notification.getSubject())
                .body(notification.getBody())
                .status(notification.getStatus())
                .channel(notification.getChannel())
                .priority(notification.getPriority())
                .createdAt(notification.getCreatedAt())
                .processedAt(notification.getProcessedAt())
                .build();
    }
}
