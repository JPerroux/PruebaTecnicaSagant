package com.sagant.pruebatecnica.adapters.out.notification;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sagant.pruebatecnica.application.port.out.NotificationDispatcherPort;
import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.domain.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LogNotificationDispatcher implements NotificationDispatcherPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(LogNotificationDispatcher.class);

    private final ObjectMapper objectMapper;

    public LogNotificationDispatcher(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(Channel channel) {
        return Channel.LOG == channel;
    }

    @Override
    public void dispatch(Notification notification) {
        LogNotificationEvent event = new LogNotificationEvent(
                notification.getId(),
                notification.getRecipient(),
                notification.getSubject(),
                notification.getBody(),
                notification.getPriority(),
                notification.getCreatedAt()
        );

        try {
            LOGGER.info("{}", objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize notification log event", exception);
        }
    }
}
