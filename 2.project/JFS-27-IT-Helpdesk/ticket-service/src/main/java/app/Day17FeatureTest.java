package app;

import model.Ticket;
import model.TicketStatus;
import model.AgentMetrics;
import service.TicketService;
import service.NotificationService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class Day17FeatureTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        System.out.println("===== DAY 17 FEATURE TEST =====");

        // SECTION 1: ENUM TESTING

        System.out.println("\n===== ENUM TESTING =====");

        check("Valid status accepted",
                TicketStatus.fromString("OPEN")
                        == TicketStatus.OPEN);

        check("Lowercase status normalized",
                TicketStatus.fromString("resolved")
                        == TicketStatus.RESOLVED);

        check("Whitespace removed",
                TicketStatus.fromString("  CLOSED  ")
                        == TicketStatus.CLOSED);

        try {
            TicketStatus.fromString("INVALID");
            check("Invalid status rejected", false);

        } catch (IllegalArgumentException e) {
            check("Invalid status rejected", true);
        }

        try {
            TicketStatus.fromString("   ");
            check("Blank status rejected", false);

        } catch (IllegalArgumentException e) {
            check("Blank status rejected", true);
        }

        // SECTION 2: TICKET INTEGRATION

        System.out.println("\n===== TICKET INTEGRATION =====");

        TicketService service = new TicketService();

        Ticket ticket = new Ticket(
                701L,
                "Laptop issue",
                "Laptop is not starting",
                "Hardware",
                "LOW",
                "open",
                "Arun",
                "Agent1"
        );

        service.createTicket(ticket);

        check("Ticket stores enum correctly",
                ticket.getStatusType() == TicketStatus.OPEN);

        check("String getter compatibility",
                "OPEN".equals(ticket.getStatus()));

        service.updateTicketStatus(701L, "in_progress");

        check("Status updated successfully",
                ticket.getStatusType()
                        == TicketStatus.IN_PROGRESS);

        service.updateTicketStatus(701L, "  closed  ");

        check("Closure timestamp recorded",
                ticket.getStatusType() == TicketStatus.CLOSED
                        && ticket.getClosedAt().isPresent());

        service.reopenTicket(701L);

        check("Ticket reopened successfully",
                ticket.getStatusType() == TicketStatus.OPEN
                        && ticket.getClosedAt().isEmpty());

        // SECTION 3: RECORD TESTING

        System.out.println("\n===== RECORD TESTING =====");

        AgentMetrics metrics =
                new AgentMetrics("Agent1", 5, 2);

        check("Record accessors working",
                metrics.agentName().equals("Agent1")
                        && metrics.resolvedTickets() == 5
                        && metrics.slaBreaches() == 2);

        check("Record equality working",
                metrics.equals(
                        new AgentMetrics("Agent1", 5, 2)));

        try {
            new AgentMetrics("Agent1", -1, 0);
            check("Negative metrics rejected", false);

        } catch (IllegalArgumentException e) {
            check("Negative metrics rejected", true);
        }

        service.updateTicketStatus(701L, "RESOLVED");

        AgentMetrics actualMetrics =
                service.getAgentMetrics("Agent1");

        System.out.println(actualMetrics);

        check("Agent performance calculated correctly",
                actualMetrics.resolvedTickets() == 1
                        && actualMetrics.slaBreaches() == 0);

        // SECTION 4: NOTIFICATION TESTING

        System.out.println("\n===== NOTIFICATION TESTING =====");

        NotificationService notificationService =
                new NotificationService();

        String notification =
                notificationService
                        .generateStatusNotification(ticket);

        System.out.println(notification);

        check("Notification contains correct details",
                notification.contains("Arun")
                        && notification.contains("701")
                        && notification.contains("Laptop issue")
                        && notification.contains("RESOLVED")
                        && notification.contains(
                                "Ticket issue has been resolved."));

        // Capture actual console notification

        ByteArrayOutputStream capturedOutput =
                new ByteArrayOutputStream();

        PrintStream originalOutput = System.out;

        try (PrintStream testOutput =
                     new PrintStream(capturedOutput)) {

            System.setOut(testOutput);

            service.updateTicketDetails(
                    701L,
                    "IN_PROGRESS",
                    "HIGH",
                    "Technician assigned"
            );

        } finally {
            System.setOut(originalOutput);
        }

        String updatedNotification =
                capturedOutput.toString();

        System.out.println(updatedNotification);

        check("Combined update notification is correct",
                updatedNotification.contains(
                        "Priority    : HIGH")
                        && updatedNotification.contains(
                                "Status      : IN_PROGRESS")
                        && ticket.getNotes().equals(
                                "Technician assigned")
                        && ticket.getPriority().equals("HIGH")
                        && ticket.getStatusType()
                                == TicketStatus.IN_PROGRESS);

        // FINAL TEST SUMMARY

        System.out.println("\n===== TEST SUMMARY =====");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));

        if (failed == 0) {
            System.out.println("All Day 17 tests passed.");
        } else {
            System.out.println("Some Day 17 tests failed.");
            System.exit(1);
        }
    }

    private static void check(String testName,
                              boolean condition) {

        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);

        } else {
            failed++;
            System.out.println("[FAIL] " + testName);
        }
    }
}