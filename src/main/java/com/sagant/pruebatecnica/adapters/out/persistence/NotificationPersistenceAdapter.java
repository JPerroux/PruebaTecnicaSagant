package com.sagant.pruebatecnica.adapters.out.persistence;

import com.sagant.pruebatecnica.application.port.out.NotificationRepositoryPort;
import com.sagant.pruebatecnica.common.mappers.NotificationMapper;
import com.sagant.pruebatecnica.domain.Notification;
import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class NotificationPersistenceAdapter implements NotificationRepositoryPort {

    private final NotificationJpaRepository notificationJpaRepository;
    private static final NotificationMapper notificationMapper = NotificationMapper.INSTANCE;

    public NotificationPersistenceAdapter(NotificationJpaRepository notificationJpaRepository) {
        this.notificationJpaRepository = notificationJpaRepository;
    }

    @Override
    public Notification save(Notification notification) {
        NotificationEntity notificationEntity = notificationMapper.toEntity(notification);
        return notificationMapper.toDomain(notificationJpaRepository.save(notificationEntity));
    }

    @Override
    public List<Notification> findPending() {
        return notificationJpaRepository.findByStatusOrderByCreatedAtAsc(NotificationStatus.PENDING).stream()
                .map(notificationMapper::toDomain)
                .toList();
    }

}
