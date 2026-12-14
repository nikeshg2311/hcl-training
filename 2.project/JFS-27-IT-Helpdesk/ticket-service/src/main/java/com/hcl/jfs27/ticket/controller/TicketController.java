package com.hcl.jfs27.ticket.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;

import com.hcl.jfs27.ticket.service.TicketOverviewService;

import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketOverviewService overviewService;

    public TicketController(
            TicketOverviewService overviewService) {

        this.overviewService = overviewService;
    }

    @GetMapping("/welcome")
    public String welcome() {

        return "Welcome to JFS-27 IT Helpdesk Ticket Service!";
    }

    @GetMapping("/config")
    public Map<String, Object> getConfiguration() {

        return overviewService.getConfiguration();
    }

    @GetMapping("/summary")
    public Map<String, Object> getTicketSummary() {

        return overviewService.getTicketSummary();
    }
}