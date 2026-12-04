package model;

public record AgentMetrics(
        String agentName,
        long resolvedTickets,
        long slaBreaches) {

    // Compact constructor
    public AgentMetrics {

        if (agentName == null || agentName.isBlank()) {
            throw new IllegalArgumentException(
                    "Agent name cannot be empty.");
        }

        if (resolvedTickets < 0 || slaBreaches < 0) {
            throw new IllegalArgumentException(
                    "Metric values cannot be negative.");
        }
    }
}