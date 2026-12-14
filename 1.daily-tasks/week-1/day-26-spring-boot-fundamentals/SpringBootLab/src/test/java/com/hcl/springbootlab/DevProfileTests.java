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
@ActiveProfiles("dev")
class DevProfileTests {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private HelpdeskProperties properties;

    @Autowired
    private HelpdeskService helpdeskService;

    @Test
    void devApplicationName() {
        assertEquals("Helpdesk Dev", properties.getAppName());
    }

    @Test
    void devMaxTickets() {
        assertEquals(10, properties.getMaxTickets());
    }

    @Test
    void devNotificationsDisabled() {
        assertFalse(properties.isNotificationsEnabled());
    }

    @Test
    void notificationBeanNotCreated() {
        assertTrue(context.getBeansOfType(
                NotificationService.class).isEmpty());
    }

    @Test
    void serviceReturnsDevConfiguration() {
        assertEquals(
            Map.of(
                "appName", "Helpdesk Dev",
                "maxTickets", 10,
                "notificationsEnabled", false
            ),
            helpdeskService.getConfiguration()
        );
    }
}