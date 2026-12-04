package model;

import java.util.Locale;

public enum TicketStatus {

    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED;

    // Convert String input into enum
    public static TicketStatus fromString(String status) {

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Ticket status cannot be empty.");
        }

        try {
            return TicketStatus.valueOf(
                    status.strip().toUpperCase(Locale.ROOT));

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid ticket status: " + status, e);
        }
    }

    // Return a meaningful status description
    public String getDescription() {

        return switch (this) {
            case OPEN -> "Ticket is awaiting action.";
            case IN_PROGRESS -> "Ticket is being worked on.";
            case RESOLVED -> "Ticket issue has been resolved.";
            case CLOSED -> "Ticket has been closed.";
        };
    }

    // Check whether the issue has been completed
    public boolean isCompleted() {

        return switch (this) {
            case RESOLVED, CLOSED -> true;
            case OPEN, IN_PROGRESS -> false;
        };
    }
}