package com.hcl.springbootlab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.ApplicationContext;

import com.hcl.springbootlab.config.HelpdeskProperties;
import com.hcl.springbootlab.service.NotificationService;
import com.hcl.springbootlab.service.HelpdeskService;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("prod")
class ProdProfileTests {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private HelpdeskProperties properties;

    @Autowired
    private HelpdeskService helpdeskService;

    @Test
    void prodApplicationName() {
        assertEquals("Helpdesk Production",
                properties.getAppName());
    }

    @Test
    void prodMaxTickets() {
        assertEquals(1000, properties.getMaxTickets());
    }

    @Test
    void prodNotificationsEnabled() {
        assertTrue(properties.isNotificationsEnabled());
    }

    @Test
    void notificationBeanCreated() {
        assertEquals(1, context.getBeansOfType(
                NotificationService.class).size());
    }

    @Test
    void serviceReturnsProdConfiguration() {
        assertEquals(
            Map.of(
                "appName", "Helpdesk Production",
                "maxTickets", 1000,
                "notificationsEnabled", true
            ),
            helpdeskService.getConfiguration()
        );
    }
}