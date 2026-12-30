package com.hcl.jfs27.ticket.service;

import org.springframework.stereotype.Service;

import com.hcl.jfs27.ticket.config.TicketProperties;

import com.hcl.jfs27.ticket.repository.TicketRecordRepository;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional(readOnly = true)
    public Map<String, Object> getTicketSummary() {

        Map<String, Object> summary = new LinkedHashMap<>();

        Map<String, Long> byStatus = new LinkedHashMap<>();
        Map<String, Long> byPriority = new LinkedHashMap<>();
        long total = 0;
        for (var row : tickets.countByStatusAndPriority()) {
            long count = row.getQuantity();
            total += count;
            byStatus.merge(row.getStatus(), count, Long::sum);
            byPriority.merge(row.getPriority(), count, Long::sum);
        }
        summary.put("totalTickets", total);
        summary.put("ticketsByStatus", byStatus);
        summary.put("ticketsByPriority", byPriority);
        summary.put("storageType", "JPA");
        return summary;
    }
}
