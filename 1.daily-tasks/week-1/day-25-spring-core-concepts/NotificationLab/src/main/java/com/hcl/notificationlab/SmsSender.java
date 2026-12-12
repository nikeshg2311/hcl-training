package com.hcl.notificationlab;

import org.springframework.stereotype.Component;

@Component
public class SmsSender implements NotificationSender {

    @Override
    public void send(String message) {
        System.out.println("SMS notification: " + message);
    }
}