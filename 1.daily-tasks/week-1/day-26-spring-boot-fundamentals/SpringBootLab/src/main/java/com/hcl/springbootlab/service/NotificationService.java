package com.hcl.springbootlab.service;

import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Service
@ConditionalOnProperty(
    prefix = "helpdesk",
    name = "notifications-enabled",
    havingValue = "true",
    matchIfMissing = false
)
public class NotificationService {

    public NotificationService() {
        System.out.println(
            "[Conditional Bean] NotificationService created"
        );
    }

    public String getStatus() {
        return "Notification service is enabled";
    }
}