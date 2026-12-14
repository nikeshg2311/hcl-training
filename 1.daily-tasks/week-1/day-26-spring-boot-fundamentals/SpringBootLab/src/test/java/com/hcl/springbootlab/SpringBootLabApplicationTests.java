package com.hcl.springbootlab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;

import com.hcl.springbootlab.service.NotificationService;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SpringBootLabApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private Environment environment;

    @Test
    void contextLoads() {
        assertNotNull(context);
    }

    @Test
    void defaultApplicationName() {
        assertEquals(
            "Helpdesk Default",
            environment.getProperty("helpdesk.app-name")
        );
    }

    @Test
    void defaultMaxTickets() {
        assertEquals(
            100,
            environment.getProperty(
                "helpdesk.max-tickets", Integer.class
            )
        );
    }

    @Test
    void defaultNotificationsDisabled() {
        assertEquals(
            Boolean.FALSE,
            environment.getProperty(
                "helpdesk.notifications-enabled", Boolean.class
            )
        );
    }

    @Test
    void notificationBeanNotCreated() {
        assertTrue(
            context.getBeansOfType(
                NotificationService.class
            ).isEmpty()
        );
    }
}