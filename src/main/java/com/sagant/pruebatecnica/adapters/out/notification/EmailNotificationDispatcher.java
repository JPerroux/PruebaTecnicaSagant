package com.sagant.pruebatecnica.adapters.out.notification;

import com.sagant.pruebatecnica.application.port.out.NotificationDispatcherPort;
import com.sagant.pruebatecnica.common.enums.Channel;
import com.sagant.pruebatecnica.domain.Notification;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "spring.mail", name = "host")
public class EmailNotificationDispatcher implements NotificationDispatcherPort {

    private final JavaMailSender javaMailSender;
    private final String from;

    public EmailNotificationDispatcher(
            JavaMailSender javaMailSender,
            @Value("${app.notifications.email.from:no-reply@sagant.local}") String from
    ) {
        this.javaMailSender = javaMailSender;
        this.from = from;
    }

    @Override
    public boolean supports(Channel channel) {
        return Channel.EMAIL == channel;
    }

    @Override
    public void dispatch(Notification notification) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(notification.getRecipient());
        message.setSubject(notification.getSubject());
        message.setText(notification.getBody());

        javaMailSender.send(message);
    }
}
