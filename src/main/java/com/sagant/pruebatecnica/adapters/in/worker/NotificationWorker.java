package com.sagant.pruebatecnica.adapters.in.worker;

import com.sagant.pruebatecnica.application.port.in.ProcessPendingNotificationsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NotificationWorker {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationWorker.class);

    private final ProcessPendingNotificationsUseCase processPendingNotificationsUseCase;

    public NotificationWorker(ProcessPendingNotificationsUseCase processPendingNotificationsUseCase) {
        this.processPendingNotificationsUseCase = processPendingNotificationsUseCase;
    }

    @Scheduled(fixedDelayString = "${app.notifications.worker-delay-ms:30000}")
    public void processPendingNotifications() {
        int processed = processPendingNotificationsUseCase.processPending();
        if (processed > 0) {
            LOGGER.info("Processed {} pending notifications", processed);
        }
    }
}
