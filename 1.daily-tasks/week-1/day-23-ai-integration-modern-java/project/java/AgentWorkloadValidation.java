import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import model.Ticket;
import model.TicketStatus;

public class AgentWorkloadValidation {

    // Original AI-generated pipeline

    public static Map<String, Long> originalPipeline(
            List<Ticket> tickets) {

        return tickets.stream()
                .filter(ticket ->
                    "OPEN".equals(ticket.getStatus())
                    || "IN_PROGRESS".equals(ticket.getStatus()))
                .filter(ticket ->
                    ticket.getAssignedTo() != null
                    && !ticket.getAssignedTo().isBlank())
                .collect(Collectors.groupingBy(
                    Ticket::getAssignedTo,
                    Collectors.counting()
                ));
    }

    // Improved pipeline

    public static Map<String, Long> improvedPipeline(
            List<Ticket> tickets) {

        return tickets.stream()
                .filter(ticket ->
                    ticket.getStatusType() == TicketStatus.OPEN
                    || ticket.getStatusType() == TicketStatus.IN_PROGRESS)
                .filter(ticket ->
                    !ticket.getAssignedTo().isBlank())
                .collect(Collectors.groupingBy(
                    ticket -> ticket.getAssignedTo().strip(),
                    Collectors.counting()
                ));
    }

    public static void main(String[] args) {

        List<Ticket> tickets = List.of(

            new Ticket(201L, "Network issue", "", "Network",
                "HIGH", "OPEN", "Employee1", "Agent1"),

            new Ticket(202L, "VPN issue", "", "Network",
                "MEDIUM", "IN_PROGRESS", "Employee2", "Agent1"),

            new Ticket(203L, "Printer issue", "", "Hardware",
                "LOW", "CLOSED", "Employee3", "Agent1"),

            new Ticket(204L, "Server issue", "", "Server",
                "CRITICAL", "OPEN", "Employee4", "Agent2"),

            new Ticket(205L, "Database issue", "", "Database",
                "HIGH", "RESOLVED", "Employee5", "Agent2"),

            new Ticket(206L, "Email issue", "", "Software",
                "MEDIUM", "IN_PROGRESS", "Employee6", "Agent2"),

            new Ticket(207L, "Mouse issue", "", "Hardware",
                "LOW", "OPEN", "Employee7", "Agent3"),

            new Ticket(208L, "Software issue", "", "Software",
                "MEDIUM", "OPEN", "Employee8", ""),

            new Ticket(209L, "Login issue", "", "Software",
                "HIGH", "IN_PROGRESS", "Employee9", null),

            new Ticket(210L, "Keyboard issue", "", "Hardware",
                "LOW", "CLOSED", "Employee10", "Agent3"),

            new Ticket(211L, "Access issue", "", "Security",
                "HIGH", "OPEN", "Employee11", "   "),

            new Ticket(212L, "Internet issue", "", "Network",
                "HIGH", "OPEN", "Employee12", "Agent1")
        );

        Map<String, Long> expected = Map.of(
                "Agent1", 3L,
                "Agent2", 2L,
                "Agent3", 1L
        );

        System.out.println("JFS-27 - PROJECT STREAM VALIDATION 2");
        System.out.println("-----------------------------------");

        // TEST 1: Normal dataset

        Map<String, Long> originalResult =
                originalPipeline(tickets);

        Map<String, Long> improvedResult =
                improvedPipeline(tickets);

        boolean originalPass = originalResult.equals(expected);

        boolean improvedPass = improvedResult.equals(expected);

        System.out.println("\n--- TEST 1: NORMAL DATASET ---");

        System.out.println("Expected: " + expected);
        System.out.println("Original AI: " + originalResult);
        System.out.println("Improved: " + improvedResult);

        System.out.println("Original AI validation: "
                + (originalPass ? "PASS" : "FAIL"));

        System.out.println("Improved validation: "
                + (improvedPass ? "PASS" : "FAIL"));

        // TEST 2: Agent name normalization

        List<Ticket> edgeTickets = List.of(

            new Ticket(301L, "Network issue", "", "Network",
                "HIGH", "OPEN", "Employee1", "Agent1"),

            new Ticket(302L, "VPN issue", "", "Network",
                "HIGH", "IN_PROGRESS", "Employee2", " Agent1 "),

            new Ticket(303L, "Server issue", "", "Server",
                "CRITICAL", "OPEN", "Employee3", "Agent2"),

            new Ticket(304L, "Email issue", "", "Software",
                "MEDIUM", "CLOSED", "Employee4", "Agent2"),

            new Ticket(305L, "Login issue", "", "Software",
                "HIGH", "OPEN", "Employee5", "   "),

            new Ticket(306L, "Access issue", "", "Security",
                "HIGH", "OPEN", "Employee6", null)
        );

        var originalNames = edgeTickets.stream()
                .map(Ticket::getAssignedTo)
                .toList();

        var originalTimestamps = edgeTickets.stream()
                .map(Ticket::getUpdatedAt)
                .toList();

        Map<String, Long> edgeExpected = Map.of(
                "Agent1", 2L,
                "Agent2", 1L
        );

        Map<String, Long> edgeOriginal =
                originalPipeline(edgeTickets);

        Map<String, Long> edgeImproved =
                improvedPipeline(edgeTickets);

        boolean edgeOriginalPass =
                edgeOriginal.equals(edgeExpected);

        boolean edgeImprovedPass =
                edgeImproved.equals(edgeExpected);

        System.out.println("\n--- TEST 2: WHITESPACE EDGE CASE ---");

        System.out.println("Expected: " + edgeExpected);
        System.out.println("Original AI: " + edgeOriginal);
        System.out.println("Improved: " + edgeImproved);

        System.out.println("Original AI validation: "
                + (edgeOriginalPass ? "PASS" : "FAIL"));

        System.out.println("Improved validation: "
                + (edgeImprovedPass ? "PASS" : "FAIL"));

        // Verify original ticket data

        boolean dataUnchanged =
                originalNames.equals(
                    edgeTickets.stream()
                        .map(Ticket::getAssignedTo)
                        .toList())
                &&
                originalTimestamps.equals(
                    edgeTickets.stream()
                        .map(Ticket::getUpdatedAt)
                        .toList());

        boolean issueDetected = !edgeOriginalPass;

        boolean finalPass = originalPass
                && improvedPass
                && issueDetected
                && edgeImprovedPass
                && dataUnchanged;

        System.out.println("\n--- FINAL VALIDATION ---");

        System.out.println("Normalization issue detected: "
                + (issueDetected ? "YES" : "NO"));

        System.out.println("Normalization correction: "
                + (edgeImprovedPass ? "PASS" : "FAIL"));

        System.out.println("Original data validation: "
                + (dataUnchanged ? "PASS" : "FAIL"));

        System.out.println("Final result: "
                + (finalPass ? "PASS" : "FAIL"));
    }
}