package com.hcl.notificationlab;

import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Primary;

@Component
@Primary
public class EmailSender implements NotificationSender {

    @Override
    public void send(String message) {
        System.out.println("Email notification: " + message);
    }
}