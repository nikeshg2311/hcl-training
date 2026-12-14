package com.hcl.jfs27.ticket;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.hcl.jfs27.ticket.config.TicketProperties;
import com.hcl.jfs27.ticket.service.TicketOverviewService;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("prod")
class TicketServiceProdTests {

    @Autowired
    private TicketProperties properties;

    @Autowired
    private TicketOverviewService overviewService;

    @Test
    void productionServiceName() {
        assertEquals(
            "JFS-27 Ticket Service - Production",
            properties.getServiceName()
        );
    }

    @Test
    void productionMaxTickets() {
        assertEquals(10000, properties.getMaxTickets());
    }

    @Test
    void productionSlaTarget() {
        assertEquals(24, properties.getSlaTargetHours());
    }

    @Test
    void productionNotificationsSetting() {
        assertTrue(properties.isNotificationsEnabled());
    }

    @Test
    void productionConfigurationServiceCorrect() {
        assertEquals(
            Map.of(
                "serviceName",
                "JFS-27 Ticket Service - Production",
                "maxTickets", 10000,
                "slaTargetHours", 24,
                "notificationsEnabled", true
            ),
            overviewService.getConfiguration()
        );
    }
}