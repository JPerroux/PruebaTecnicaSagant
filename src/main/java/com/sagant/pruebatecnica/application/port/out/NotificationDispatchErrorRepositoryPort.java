package com.sagant.pruebatecnica.application.port.out;

import com.sagant.pruebatecnica.domain.NotificationDispatchError;

public interface NotificationDispatchErrorRepositoryPort {

    NotificationDispatchError save(NotificationDispatchError error);
}
