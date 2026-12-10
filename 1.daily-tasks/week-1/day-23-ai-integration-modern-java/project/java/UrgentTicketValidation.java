import java.util.Comparator;
import java.util.List;
import model.Ticket;
import model.TicketStatus;

public class UrgentTicketValidation {

    public static void main(String[] args) {

        List<Ticket> tickets = List.of(
            new Ticket(101L, "Network failure", "", "Network",
                    "HIGH", "OPEN", "Employee1", "Agent1"),

            new Ticket(102L, "Server down", "", "Server",
                    "CRITICAL", "IN_PROGRESS", "Employee2", "Agent2"),

            new Ticket(103L, "Printer issue", "", "Hardware",
                    "HIGH", "CLOSED", "Employee3", "Agent1"),

            new Ticket(104L, "Database failure", "", "Database",
                    "CRITICAL", "RESOLVED", "Employee4", "Agent2"),

            new Ticket(105L, "Software update", "", "Software",
                    "MEDIUM", "OPEN", "Employee5", "Agent3"),

            new Ticket(106L, "Mouse issue", "", "Hardware",
                    "LOW", "IN_PROGRESS", "Employee6", "Agent3"),

            new Ticket(107L, "Security incident", "", "Security",
                    "CRITICAL", "OPEN", "Employee7", "Agent1"),

            new Ticket(108L, "VPN failure", "", "Network",
                    "HIGH", "IN_PROGRESS", "Employee8", "Agent2"),

            new Ticket(109L, "Keyboard issue", "", "Hardware",
                    "LOW", "CLOSED", "Employee9", "Agent3"),

            new Ticket(110L, "Email issue", "", "Software",
                    "MEDIUM", "RESOLVED", "Employee10", "Agent1")
        );

        List<String> originalSnapshot = tickets.stream()
                .map(Ticket::toString)
                .toList();

        var originalTimestamps = tickets.stream()
                .map(Ticket::getUpdatedAt)
                .toList();

        List<Long> expectedIds = List.of(
                101L, 102L, 107L, 108L);

        // VERSION 1: Original Copilot-generated pipeline

        List<Ticket> aiResult = tickets.stream()
                .filter(ticket ->
                    ("HIGH".equals(ticket.getPriority()) ||
                     "CRITICAL".equals(ticket.getPriority()))
                    &&
                    ("OPEN".equals(ticket.getStatus()) ||
                     "IN_PROGRESS".equals(ticket.getStatus())))
                .sorted(Comparator.comparing(Ticket::getTicketId))
                .toList();

        // VERSION 2: Improved enum-based pipeline

        List<Ticket> improvedResult = tickets.stream()
                .filter(ticket ->
                    "HIGH".equals(ticket.getPriority()) ||
                    "CRITICAL".equals(ticket.getPriority()))
                .filter(ticket ->
                    ticket.getStatusType() == TicketStatus.OPEN ||
                    ticket.getStatusType() == TicketStatus.IN_PROGRESS)
                .sorted(Comparator.comparing(Ticket::getTicketId))
                .toList();

        System.out.println("JFS-27 - PROJECT STREAM VALIDATION 1");
        System.out.println("-----------------------------------");

        System.out.println("\n--- ORIGINAL AI OUTPUT ---");

        aiResult.forEach(ticket ->
                System.out.printf("%d | %s | %s | %s%n",
                        ticket.getTicketId(),
                        ticket.getTitle(),
                        ticket.getPriority(),
                        ticket.getStatus()));

        System.out.println("Total: " + aiResult.size());

        System.out.println("\n--- IMPROVED OUTPUT ---");

        improvedResult.forEach(ticket ->
                System.out.printf("%d | %s | %s | %s%n",
                        ticket.getTicketId(),
                        ticket.getTitle(),
                        ticket.getPriority(),
                        ticket.getStatus()));

        System.out.println("Total: " + improvedResult.size());

        // Extract IDs for validation

        List<Long> aiIds = aiResult.stream()
                .map(Ticket::getTicketId)
                .toList();

        List<Long> improvedIds = improvedResult.stream()
                .map(Ticket::getTicketId)
                .toList();

        boolean aiPass = aiIds.equals(expectedIds);

        boolean improvedPass = improvedIds.equals(expectedIds);

        boolean equivalent = aiIds.equals(improvedIds);

        boolean originalUnchanged =
                originalSnapshot.equals(
                    tickets.stream()
                           .map(Ticket::toString)
                           .toList())
                &&
                originalTimestamps.equals(
                    tickets.stream()
                           .map(Ticket::getUpdatedAt)
                           .toList());

        System.out.println("\n--- VALIDATION RESULTS ---");

        System.out.println("Expected IDs: " + expectedIds);
        System.out.println("AI result IDs: " + aiIds);
        System.out.println("Improved IDs: " + improvedIds);

        System.out.println("Original AI validation: "
                + (aiPass ? "PASS" : "FAIL"));

        System.out.println("Improved code validation: "
                + (improvedPass ? "PASS" : "FAIL"));

        System.out.println("Output equivalence: "
                + (equivalent ? "PASS" : "FAIL"));

        System.out.println("Original data validation: "
                + (originalUnchanged ? "PASS" : "FAIL"));

        boolean finalPass = aiPass && improvedPass
                && equivalent && originalUnchanged;

        System.out.println("Final result: "
                + (finalPass ? "PASS" : "FAIL"));
    }
}