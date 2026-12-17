package com.hcl.jfs27.ticket.service;

import org.springframework.stereotype.Service;

import com.hcl.jfs27.ticket.config.TicketProperties;

import com.hcl.jfs27.ticket.repository.TicketRecordRepository;
import com.hcl.jfs27.ticket.entity.TicketRecord;
import java.util.stream.Collectors;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class TicketOverviewService {

    private final TicketProperties properties;
    private final TicketRecordRepository tickets;

    public TicketOverviewService(
            TicketProperties properties,
            TicketRecordRepository tickets) {

        this.properties = properties;
        this.tickets = tickets;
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

        var records = tickets.findAll();
        summary.put("totalTickets", records.size());
        summary.put("ticketsByStatus", records.stream().collect(
                Collectors.groupingBy(TicketRecord::getStatus, Collectors.counting())));
        summary.put("ticketsByPriority", records.stream().collect(
                Collectors.groupingBy(TicketRecord::getPriority, Collectors.counting())));
        summary.put("storageType", "JPA");
        return summary;
    }
}
