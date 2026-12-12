package com.hcl.notificationlab;

import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Repository
public class NotificationRepository {

    private final List<String> notifications = new ArrayList<>();

    public void save(String message) {
        notifications.add(message);
        System.out.println("[Repository] Notification saved");
    }

    public List<String> findAll() {
        return new ArrayList<>(notifications);
    }
}