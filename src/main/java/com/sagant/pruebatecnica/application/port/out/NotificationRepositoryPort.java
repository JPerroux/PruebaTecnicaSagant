package com.sagant.pruebatecnica.application.port.out;

import com.sagant.pruebatecnica.domain.Notification;

import java.util.List;

public interface NotificationRepositoryPort {

    Notification save(Notification notification);

    List<Notification> findPending();
}
