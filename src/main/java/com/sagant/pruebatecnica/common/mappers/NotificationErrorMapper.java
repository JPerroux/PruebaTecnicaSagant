package com.sagant.pruebatecnica.common.mappers;

import com.sagant.pruebatecnica.adapters.out.persistence.NotificationDispatchErrorEntity;
import com.sagant.pruebatecnica.domain.NotificationDispatchError;

public final class NotificationErrorMapper {

    public static NotificationDispatchErrorEntity toEntity(NotificationDispatchError error) {
        NotificationDispatchErrorEntity entity = new NotificationDispatchErrorEntity();
        entity.setId(error.id());
        entity.setNotificationId(error.notificationId());
        entity.setChannel(error.channel());
        entity.setPriority(error.priority());
        entity.setErrorType(error.errorType());
        entity.setErrorMessage(error.errorMessage());
        entity.setFailedAt(error.failedAt());
        return entity;
    }

    public static NotificationDispatchError toDomain(NotificationDispatchErrorEntity entity) {
        return new NotificationDispatchError(
                entity.getId(),
                entity.getNotificationId(),
                entity.getChannel(),
                entity.getPriority(),
                entity.getErrorType(),
                entity.getErrorMessage(),
                entity.getFailedAt()
        );
    }
}

