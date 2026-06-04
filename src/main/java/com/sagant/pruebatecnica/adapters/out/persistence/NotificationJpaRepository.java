package com.sagant.pruebatecnica.adapters.out.persistence;

import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationJpaRepository extends JpaRepository<NotificationEntity, UUID> {

    List<NotificationEntity> findByStatusOrderByCreatedAtAsc(NotificationStatus status);
}
