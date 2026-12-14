package com.hcl.jfs27.ticket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import model.Ticket;
import repository.InMemoryRepository;
import service.TicketService;
import service.NotificationService;
import strategy.RoundRobinAssignmentStrategy;

@Configuration
public class TicketBeanConfig {

    @Bean
    public TicketService ticketService() {
        return new TicketService();
    }

    @Bean
    public InMemoryRepository<Ticket, Long> ticketRepository() {

        return new InMemoryRepository<>(
                Ticket::getTicketId);
    }

    @Bean
    public NotificationService notificationService() {
        return new NotificationService();
    }

    @Bean
    public RoundRobinAssignmentStrategy assignmentStrategy() {
        return new RoundRobinAssignmentStrategy();
    }
}