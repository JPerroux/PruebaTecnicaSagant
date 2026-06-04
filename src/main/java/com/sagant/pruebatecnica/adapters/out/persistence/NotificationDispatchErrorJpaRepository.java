package com.sagant.pruebatecnica.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationDispatchErrorJpaRepository extends JpaRepository<NotificationDispatchErrorEntity, UUID> {
}
