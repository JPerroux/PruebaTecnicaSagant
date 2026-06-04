package com.sagant.pruebatecnica.adapters.out.persistence;

import com.sagant.pruebatecnica.common.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface NotificationJpaRepository extends JpaRepository<NotificationEntity, UUID> {

    @Query("""
            select notification
            from NotificationEntity notification
            where notification.status = :status
            order by
                case notification.priority
                    when com.sagant.pruebatecnica.common.enums.Priority.HIGH then 0
                    when com.sagant.pruebatecnica.common.enums.Priority.MEDIUM then 1
                    when com.sagant.pruebatecnica.common.enums.Priority.LOW then 2
                end,
                notification.createdAt asc
            """)
    List<NotificationEntity> findPendingOrderedByPriority(NotificationStatus status);
}
