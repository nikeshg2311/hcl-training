package com.hcl.jfs27.ticket.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "helpdesk.ticket")
public class TicketProperties {

    private String serviceName;
    private int maxTickets;
    private int slaTargetHours;
    private boolean notificationsEnabled;

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public int getMaxTickets() {
        return maxTickets;
    }

    public void setMaxTickets(int maxTickets) {
        this.maxTickets = maxTickets;
    }

    public int getSlaTargetHours() {
        return slaTargetHours;
    }

    public void setSlaTargetHours(int slaTargetHours) {
        this.slaTargetHours = slaTargetHours;
    }

    public boolean isNotificationsEnabled() {
        return notificationsEnabled;
    }

    public void setNotificationsEnabled(
            boolean notificationsEnabled) {

        this.notificationsEnabled = notificationsEnabled;
    }
}