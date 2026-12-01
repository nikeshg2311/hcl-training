package strategy;

import model.Ticket;
import java.util.List;

public class RoundRobinAssignmentStrategy implements AssignmentStrategy {

    private int currentIndex = 0;

    @Override
    public String assignTicket(Ticket ticket, List<String> agents) {

        if (agents == null || agents.isEmpty()) {
            throw new IllegalArgumentException(
                    "Agent list cannot be empty."
            );
        }

        // DAY 15: Change 1 - Validate individual agent names
        if (agents.stream().anyMatch(
                agent -> agent == null || agent.isBlank())) {

            throw new IllegalArgumentException(
                    "Agent names cannot be null or empty.");
        }

        // DAY 15: Change 2 - Prevent invalid index
        currentIndex = currentIndex % agents.size();

        String assignedAgent = agents.get(currentIndex);

        currentIndex = (currentIndex + 1) % agents.size();

        System.out.println(
                "Ticket " + ticket.getTicketId()
                        + " assigned to " + assignedAgent
        );

        return assignedAgent;
    }
}