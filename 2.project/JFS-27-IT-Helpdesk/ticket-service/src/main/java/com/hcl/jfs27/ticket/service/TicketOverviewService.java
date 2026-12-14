package com.hcl.jfs27.ticket.service;

import org.springframework.stereotype.Service;

import com.hcl.jfs27.ticket.config.TicketProperties;

import service.TicketService;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class TicketOverviewService {

    private final TicketProperties properties;
    private final TicketService ticketService;

    public TicketOverviewService(
            TicketProperties properties,
            TicketService ticketService) {

        this.properties = properties;
        this.ticketService = ticketService;
    }

    public Map<String, Object> getConfiguration() {

        Map<String, Object> config = new LinkedHashMap<>();

        config.put("serviceName",
                properties.getServiceName());

        config.put("maxTickets",
                properties.getMaxTickets());

        config.put("slaTargetHours",
                properties.getSlaTargetHours());

        config.put("notificationsEnabled",
                properties.isNotificationsEnabled());

        return config;
    }

    public Map<String, Object> getTicketSummary() {

        Map<String, Object> summary = new LinkedHashMap<>();

        summary.put("totalTickets",
                ticketService.getAllTickets().size());

        summary.put("ticketsByStatus",
                ticketService.getTicketsByStatus());

        summary.put("ticketsByPriority",
                ticketService.getTicketsByPriority());

        summary.put("storageType", "IN_MEMORY");

        return summary;
    }
}