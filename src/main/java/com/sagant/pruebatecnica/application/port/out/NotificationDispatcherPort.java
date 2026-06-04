package com.sagant.pruebatecnica.application.port.out;

import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.domain.Notification;

public interface NotificationDispatcherPort {

    boolean supports(Channel channel);

    void dispatch(Notification notification);
}
