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
@ActiveProfiles("test")
class TestProfileTests {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private HelpdeskProperties properties;

    @Autowired
    private HelpdeskService helpdeskService;

    @Test
    void testApplicationName() {
        assertEquals("Helpdesk Test", properties.getAppName());
    }

    @Test
    void testMaxTickets() {
        assertEquals(5, properties.getMaxTickets());
    }

    @Test
    void testNotificationsDisabled() {
        assertFalse(properties.isNotificationsEnabled());
    }

    @Test
    void notificationBeanNotCreated() {
        assertTrue(context.getBeansOfType(
                NotificationService.class).isEmpty());
    }

    @Test
    void serviceReturnsTestConfiguration() {
        assertEquals(
            Map.of(
                "appName", "Helpdesk Test",
                "maxTickets", 5,
                "notificationsEnabled", false
            ),
            helpdeskService.getConfiguration()
        );
    }
}