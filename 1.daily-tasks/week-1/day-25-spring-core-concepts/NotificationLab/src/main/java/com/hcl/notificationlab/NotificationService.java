package com.hcl.notificationlab;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Qualifier;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationSender defaultSender;
    private final NotificationSender smsSender;
    private final NotificationFormatter formatter;
    private final NotificationRepository repository;

    public NotificationService(
            NotificationSender defaultSender,
            @Qualifier("smsSender") NotificationSender smsSender,
            NotificationFormatter formatter,
            NotificationRepository repository) {

        this.defaultSender = defaultSender;
        this.smsSender = smsSender;
        this.formatter = formatter;
        this.repository = repository;

        System.out.println("NotificationService constructor called");
    }

    public void sendDefaultNotification(String message) {

        String formattedMessage = formatter.format(message);

        defaultSender.send(formattedMessage);

        repository.save(formattedMessage);
    }

    public void sendSmsNotification(String message) {

        String formattedMessage = formatter.format(message);

        smsSender.send(formattedMessage);

        repository.save(formattedMessage);
    }

    public List<String> getNotificationHistory() {
        return repository.findAll();
    }
}