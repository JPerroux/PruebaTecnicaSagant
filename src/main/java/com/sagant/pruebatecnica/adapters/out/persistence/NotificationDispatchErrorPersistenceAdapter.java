package com.sagant.pruebatecnica.adapters.out.persistence;

import com.sagant.pruebatecnica.application.port.out.NotificationDispatchErrorRepositoryPort;
import com.sagant.pruebatecnica.common.mappers.NotificationErrorMapper;
import com.sagant.pruebatecnica.domain.NotificationDispatchError;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationDispatchErrorPersistenceAdapter implements NotificationDispatchErrorRepositoryPort {

    private final NotificationDispatchErrorJpaRepository repository;

    public NotificationDispatchErrorPersistenceAdapter(NotificationDispatchErrorJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public NotificationDispatchError save(NotificationDispatchError error) {
        return NotificationErrorMapper.toDomain(repository.save(NotificationErrorMapper.toEntity(error)));
    }

}
