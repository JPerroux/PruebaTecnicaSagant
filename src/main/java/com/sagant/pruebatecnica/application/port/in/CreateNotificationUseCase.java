package com.sagant.pruebatecnica.application.port.in;

import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationRequestDto;
import com.sagant.pruebatecnica.adapters.in.rest.CreateNotificationResponseDto;

public interface CreateNotificationUseCase {

    CreateNotificationResponseDto create(CreateNotificationRequestDto command);
}
