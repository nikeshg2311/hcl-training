package service;

import model.Ticket;

public class NotificationService {

    public String generateStatusNotification(Ticket ticket) {

        return """
                ===== TICKET STATUS NOTIFICATION =====

                Dear %s,

                Your support ticket has been updated.

                Ticket ID   : %d
                Title       : %s
                Priority    : %s
                Status      : %s
                Description : %s

                Thank you,
                JFS-27 IT Helpdesk Team

                ======================================
                """.formatted(
                        ticket.getCreatedBy(),
                        ticket.getTicketId(),
                        ticket.getTitle(),
                        ticket.getPriority(),
                        ticket.getStatus(),
                        ticket.getStatusType().getDescription()
                );
    }
}