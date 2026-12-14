package com.hcl.springbootlab.controller;

import com.hcl.springbootlab.service.HelpdeskService;
import com.hcl.springbootlab.service.NotificationService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/helpdesk")
public class HelpdeskController {

    private final HelpdeskService helpdeskService;
    private final Optional<NotificationService> notificationService;

    public HelpdeskController(
            HelpdeskService helpdeskService,
            Optional<NotificationService> notificationService) {

        this.helpdeskService = helpdeskService;
        this.notificationService = notificationService;
    }

    @GetMapping("/welcome")
    public String welcome() {
        return "Welcome to JFS-27 IT Helpdesk!";
    }

    @GetMapping("/config")
    public Map<String, Object> getConfiguration() {
        return helpdeskService.getConfiguration();
    }

    @GetMapping("/notifications")
    public Map<String, Object> getNotificationStatus() {

        return Map.of(
            "beanAvailable", notificationService.isPresent(),
            "message", notificationService
                .map(NotificationService::getStatus)
                .orElse("Notification service is disabled")
        );
    }
}