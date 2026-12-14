package com.hcl.jfs27.ticket;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.ApplicationContext;

import com.hcl.jfs27.ticket.config.TicketProperties;
import com.hcl.jfs27.ticket.service.TicketOverviewService;

import service.TicketService;
import service.NotificationService;
import repository.InMemoryRepository;
import strategy.RoundRobinAssignmentStrategy;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
class TicketServiceDevTests {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private TicketProperties properties;

    @Autowired
    private TicketOverviewService overviewService;

    @Test
    void contextLoads() {
        assertNotNull(context);
    }

    @Test
    void ticketServiceBeanAvailable() {
        assertNotNull(context.getBean(TicketService.class));
    }

    @Test
    void repositoryBeanAvailable() {
        assertNotNull(context.getBean(InMemoryRepository.class));
    }

    @Test
    void notificationBeanAvailable() {
        assertNotNull(context.getBean(NotificationService.class));
    }

    @Test
    void assignmentStrategyBeanAvailable() {
        assertNotNull(
            context.getBean(RoundRobinAssignmentStrategy.class)
        );
    }

    @Test
    void devConfigurationCorrect() {
        assertEquals(
            "JFS-27 Ticket Service - Development",
            properties.getServiceName()
        );

        assertEquals(50, properties.getMaxTickets());
        assertEquals(2, properties.getSlaTargetHours());
        assertFalse(properties.isNotificationsEnabled());
    }

    @Test
    void configurationServiceCorrect() {
        assertEquals(
            Map.of(
                "serviceName",
                "JFS-27 Ticket Service - Development",
                "maxTickets", 50,
                "slaTargetHours", 2,
                "notificationsEnabled", false
            ),
            overviewService.getConfiguration()
        );
    }

    @Test
    void initialTicketSummaryCorrect() {
        assertEquals(
            Map.of(
                "totalTickets", 0,
                "ticketsByStatus", Map.of(),
                "ticketsByPriority", Map.of(),
                "storageType", "IN_MEMORY"
            ),
            overviewService.getTicketSummary()
        );
    }
}
